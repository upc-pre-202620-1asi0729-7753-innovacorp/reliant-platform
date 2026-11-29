package com.innovacorp.reliant.platform.notifications.interfaces.rest;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.application.queryservices.AlertQueryService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.AttendAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAlertByIdQuery;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAllAlertsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.resources.AlertResource;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.transform.AlertResourceFromEntityAssembler;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Alerts of the authenticated organization (TS17). Alerts are raised by the platform from integration events, never
 * through this API; users list them and mark them as attended (US34).
 */
@RestController
@RequestMapping(value = "/api/v1/alerts", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Alerts", description = "In-app alert endpoints")
public class AlertsController {
    private final AlertCommandService commandService;
    private final AlertQueryService queryService;
    private final CurrentUserProvider currentUserProvider;

    public AlertsController(AlertCommandService commandService, AlertQueryService queryService, CurrentUserProvider currentUserProvider) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Get the alerts of the authenticated organization", description = "Most recent first. Optional ?status=GENERATED|ATTENDED|ESCALATED.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alerts retrieved", content = @Content(schema = @Schema(implementation = AlertResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid status")
    })
    public ResponseEntity<?> getAllAlerts(@RequestParam(required = false) String status,
                                          @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        try {
            var organizationId = new OrganizationId(currentUserProvider.current().organizationId());
            var statusFilter = status == null || status.isBlank() ? null : AlertStatus.fromString(status);
            var alerts = queryService.handle(new GetAllAlertsByOrganizationIdQuery(organizationId, statusFilter));
            return ResponseEntity.ok(alerts.stream().map(AlertResourceFromEntityAssembler::toResourceFromEntity).toList());
        } catch (IllegalArgumentException e) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.validationError("status", e.getMessage()));
        }
    }

    @GetMapping("/{alertId}")
    @Operation(summary = "Get an alert by id", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alert found", content = @Content(schema = @Schema(implementation = AlertResource.class))),
            @ApiResponse(responseCode = "404", description = "Alert not found")
    })
    public ResponseEntity<?> getAlertById(@PathVariable Long alertId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var organizationId = currentUserProvider.current().organizationId();
        var alert = queryService.handle(new GetAlertByIdQuery(alertId)).filter(a -> a.isOwnedBy(organizationId));
        if (alert.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("alert", alertId.toString()));
        }
        return ResponseEntity.ok(AlertResourceFromEntityAssembler.toResourceFromEntity(alert.get()));
    }

    @PatchMapping("/{alertId}/attention")
    @Operation(summary = "Mark an alert as attended", description = "Records the authenticated user and the time (US34).", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alert attended", content = @Content(schema = @Schema(implementation = AlertResource.class))),
            @ApiResponse(responseCode = "404", description = "Alert not found"),
            @ApiResponse(responseCode = "422", description = "Alert already attended")
    })
    public ResponseEntity<?> attendAlert(@PathVariable Long alertId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var result = commandService.handle(new AttendAlertCommand(alertId));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, AlertResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }
}
