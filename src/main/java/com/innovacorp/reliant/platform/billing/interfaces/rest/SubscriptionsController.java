package com.innovacorp.reliant.platform.billing.interfaces.rest;

import com.innovacorp.reliant.platform.billing.application.commandservices.SubscriptionCommandService;
import com.innovacorp.reliant.platform.billing.application.queryservices.SubscriptionQueryService;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetSubscriptionByIdQuery;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.CreateSubscriptionResource;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.SubscriptionResource;
import com.innovacorp.reliant.platform.billing.interfaces.rest.transform.CreateSubscriptionCommandFromResourceAssembler;
import com.innovacorp.reliant.platform.billing.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Subscriptions of the authenticated organization. There is no organization parameter anywhere:
 * the bearer token already says which organization the caller belongs to.
 */
@RestController
@RequestMapping(value = "/api/v1/subscriptions", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Subscription management endpoints")
public class SubscriptionsController {
    private final SubscriptionCommandService commandService;
    private final SubscriptionQueryService queryService;
    private final CurrentUserProvider currentUserProvider;

    public SubscriptionsController(SubscriptionCommandService commandService, SubscriptionQueryService queryService, CurrentUserProvider currentUserProvider) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    @Operation(summary = "Subscribe the authenticated organization to a plan",
            description = "Cancels the current active subscription, if any. The plan must serve the organization's segment.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subscription created", content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "403", description = "Administrator role required"),
            @ApiResponse(responseCode = "404", description = "Plan not found"),
            @ApiResponse(responseCode = "422", description = "The plan does not serve the organization's segment")
    })
    public ResponseEntity<?> createSubscription(@Valid @RequestBody CreateSubscriptionResource resource,
                                                @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var command = CreateSubscriptionCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = commandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(result, SubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get the subscriptions of the authenticated organization", description = "Most recent first; at most one is ACTIVE.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscriptions retrieved", content = @Content(schema = @Schema(implementation = SubscriptionResource.class)))
    })
    public ResponseEntity<List<SubscriptionResource>> getAllSubscriptions(@RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var organizationId = new OrganizationId(currentUserProvider.current().organizationId());
        var subscriptions = queryService.handle(new GetAllSubscriptionsByOrganizationIdQuery(organizationId));
        return ResponseEntity.ok(subscriptions.stream().map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    @GetMapping("/{subscriptionId}")
    @Operation(summary = "Get a subscription by id", description = "Subscriptions of other organizations are reported as not found.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription found", content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "404", description = "Subscription not found")
    })
    public ResponseEntity<?> getSubscriptionById(@PathVariable Long subscriptionId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var organizationId = currentUserProvider.current().organizationId();
        var subscription = queryService.handle(new GetSubscriptionByIdQuery(subscriptionId))
                .filter(s -> s.isOwnedBy(organizationId));
        if (subscription.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("subscription", subscriptionId.toString()));
        }
        return ResponseEntity.ok(SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription.get()));
    }
}
