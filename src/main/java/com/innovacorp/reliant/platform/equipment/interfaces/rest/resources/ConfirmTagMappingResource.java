package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "ConfirmTagMappingRequest",
        description = "Role of the tag, the subsystem it belongs to and, for ANALOG_READING, the process parameter and unit. OTHER marks the tag as ignored.",
        example = "{\"role\": \"ANALOG_READING\", \"subsystemId\": 3, \"parameter\": \"oxygen_flow\", \"unitSymbol\": \"lpm\"}")
public record ConfirmTagMappingResource(
        @NotBlank(message = "{validation.not-blank}")
        @Pattern(regexp = "(?i)ANALOG_READING|STATUS_FLAG|RECIPE_NUMBER|SPRAY_ACTIVE|OTHER")
        @Schema(example = "ANALOG_READING") String role,
        @Schema(example = "3", nullable = true) Long subsystemId,
        @Schema(example = "oxygen_flow", nullable = true) String parameter,
        @Schema(example = "lpm", nullable = true) String unitSymbol
) {
}
