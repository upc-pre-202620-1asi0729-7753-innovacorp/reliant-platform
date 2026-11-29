package com.innovacorp.reliant.platform.iam.interfaces.rest;

import com.innovacorp.reliant.platform.iam.application.commandservices.UserPreferencesCommandService;
import com.innovacorp.reliant.platform.iam.application.queryservices.UserPreferencesQueryService;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetUserPreferencesByUserIdQuery;
import com.innovacorp.reliant.platform.iam.interfaces.rest.resources.UpdateUserPreferencesResource;
import com.innovacorp.reliant.platform.iam.interfaces.rest.resources.UserPreferencesResource;
import com.innovacorp.reliant.platform.iam.interfaces.rest.transform.UpdateUserPreferencesCommandFromResourceAssembler;
import com.innovacorp.reliant.platform.iam.interfaces.rest.transform.UserPreferencesResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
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

/**
 * Preferences of the authenticated user: measurement units (US58) and alert channels (US33).
 * There is no user id in the path: the token says who the user is.
 */
@RestController
@RequestMapping(value = "/api/v1/users/me/preferences", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "User management endpoints")
public class UserPreferencesController {
    private final UserPreferencesCommandService commandService;
    private final UserPreferencesQueryService queryService;
    private final CurrentUserProvider currentUserProvider;

    public UserPreferencesController(UserPreferencesCommandService commandService, UserPreferencesQueryService queryService, CurrentUserProvider currentUserProvider) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @Operation(summary = "Get the preferences of the authenticated user", description = "Returns the defaults (metric units, in-app alerts) until the user saves their own.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Preferences retrieved", content = @Content(schema = @Schema(implementation = UserPreferencesResource.class)))
    })
    public ResponseEntity<UserPreferencesResource> getPreferences(@RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var currentUser = currentUserProvider.current();
        var preferences = queryService.handle(new GetUserPreferencesByUserIdQuery(currentUser.userId()))
                .orElseGet(() -> UserPreferences.defaultsFor(currentUser.userId(), new OrganizationId(currentUser.organizationId())));
        return ResponseEntity.ok(UserPreferencesResourceFromEntityAssembler.toResourceFromEntity(preferences));
    }

    @PutMapping
    @Operation(summary = "Save the preferences of the authenticated user", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Preferences saved", content = @Content(schema = @Schema(implementation = UserPreferencesResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid unit or severity")
    })
    public ResponseEntity<?> updatePreferences(@Valid @RequestBody UpdateUserPreferencesResource resource,
                                               @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var currentUser = currentUserProvider.current();
        var command = UpdateUserPreferencesCommandFromResourceAssembler.toCommandFromResource(currentUser.userId(), currentUser.organizationId(), resource);
        var result = commandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(result, UserPreferencesResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }
}
