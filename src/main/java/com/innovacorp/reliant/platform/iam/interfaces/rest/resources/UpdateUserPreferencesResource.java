package com.innovacorp.reliant.platform.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "UpdateUserPreferencesRequest")
public record UpdateUserPreferencesResource(
        @NotBlank @Pattern(regexp = "(?i)CELSIUS|FAHRENHEIT") @Schema(example = "CELSIUS") String temperatureUnit,
        @NotBlank @Pattern(regexp = "(?i)BAR|PSI") @Schema(example = "BAR") String pressureUnit,
        @NotBlank @Pattern(regexp = "(?i)LPM|SCFH") @Schema(example = "LPM") String flowUnit,
        @Schema(example = "true") boolean alertsInApp,
        @Schema(example = "true") boolean alertsByEmail,
        @NotBlank @Pattern(regexp = "(?i)WARNING|CRITICAL") @Schema(example = "WARNING") String minimumAlertSeverity
) {
}
