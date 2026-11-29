package com.innovacorp.reliant.platform.notifications.interfaces.rest;

import com.innovacorp.reliant.platform.notifications.application.commandservices.NewsletterSubscriptionCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.SubscribeToNewsletterCommand;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.resources.NewsletterSubscriptionResource;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.resources.SubscribeToNewsletterResource;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.transform.NewsletterSubscriptionResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Public endpoint used by the landing page newsletter form (US49, TS18). No token required. */
@RestController
@RequestMapping(value = "/api/v1/newsletter/subscriptions", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Newsletter", description = "Newsletter subscription endpoints (public)")
public class NewsletterSubscriptionsController {
    private final NewsletterSubscriptionCommandService commandService;

    public NewsletterSubscriptionsController(NewsletterSubscriptionCommandService commandService) {
        this.commandService = commandService;
    }

    @PostMapping
    @Operation(summary = "Subscribe an e-mail to the InnovaCorp newsletter", description = "Registers the e-mail in the Mailchimp audience.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subscribed", content = @Content(schema = @Schema(implementation = NewsletterSubscriptionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid e-mail"),
            @ApiResponse(responseCode = "409", description = "E-mail already subscribed"),
            @ApiResponse(responseCode = "503", description = "Mailchimp unavailable or not configured")
    })
    public ResponseEntity<?> subscribe(@Valid @RequestBody SubscribeToNewsletterResource resource,
                                       @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var result = commandService.handle(new SubscribeToNewsletterCommand(resource.email(), resource.source()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, NewsletterSubscriptionResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }
}
