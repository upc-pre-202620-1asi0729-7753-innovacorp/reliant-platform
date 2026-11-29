package com.innovacorp.reliant.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserPreferencesResponse", description = "Measurement units and alert channels of the authenticated user")
public record UserPreferencesResource(
        @Schema(example = "1") Long userId,
        @Schema(example = "CELSIUS") String temperatureUnit,
        @Schema(example = "BAR") String pressureUnit,
        @Schema(example = "LPM") String flowUnit,
        @Schema(example = "true") boolean alertsInApp,
        @Schema(example = "false") boolean alertsByEmail,
        @Schema(example = "WARNING") String minimumAlertSeverity,
        @Schema(description = "false until the user saves their own preferences", example = "true") boolean persisted
) {
}
