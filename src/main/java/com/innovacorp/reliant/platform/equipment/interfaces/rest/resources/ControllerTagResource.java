package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ControllerTagResponse")
public record ControllerTagResource(
        Long id,
        Long hvofSystemId,
        Long controllerId,
        @Schema(example = "FDR.Oxygen_Flow") String tagName,
        @Schema(example = "REAL") String dataType,
        @Schema(example = "REAL", allowableValues = {"BOOLEAN", "INTEGER", "REAL", "STRING"}) String canonicalType,
        String description,
        @Schema(example = "MAPPED", allowableValues = {"DISCOVERED", "MAPPED", "IGNORED"}) String status,
        @Schema(example = "ANALOG_READING", allowableValues = {"ANALOG_READING", "STATUS_FLAG", "RECIPE_NUMBER", "SPRAY_ACTIVE", "OTHER"}) String role,
        @Schema(description = "Proposed on import from the subsystem alias in the tag name; confirmed on mapping", example = "3") Long subsystemId,
        @Schema(example = "oxygen_flow") String parameter,
        @Schema(example = "lpm") String unitSymbol,
        @Schema(description = "User who confirmed or corrected the mapping") Long confirmedByUserId
) {
}
