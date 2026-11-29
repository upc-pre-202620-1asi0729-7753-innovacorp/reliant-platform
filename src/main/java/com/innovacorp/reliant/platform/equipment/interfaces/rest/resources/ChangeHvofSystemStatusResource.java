package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "ChangeHvofSystemStatusRequest", example = "{\"status\": \"MAINTENANCE\"}")
public record ChangeHvofSystemStatusResource(
        @NotBlank(message = "{validation.not-blank}")
        @Pattern(regexp = "(?i)ACTIVE|MAINTENANCE|OUT_OF_SERVICE")
        @Schema(example = "MAINTENANCE", allowableValues = {"ACTIVE", "MAINTENANCE", "OUT_OF_SERVICE"})
        String status
) {
}
