package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

@Schema(name = "ImportControllerTagsRequest",
        example = "{\"tags\": [{\"tagName\": \"HVOF.Oxygen_Flow\", \"dataType\": \"REAL\", \"description\": \"Oxygen flow (lpm)\"}, {\"tagName\": \"HVOF.Fuel_Flow\", \"dataType\": \"REAL\", \"description\": \"Kerosene flow (lph)\"}, {\"tagName\": \"HVOF.Spray_On\", \"dataType\": \"BOOL\", \"description\": \"Gun firing\"}]}")
public record ImportControllerTagsResource(
        @NotEmpty(message = "{validation.not-empty}") @Valid List<ControllerTagItemResource> tags
) {
    public record ControllerTagItemResource(
            @NotBlank(message = "{validation.not-blank}") String tagName,
            @NotBlank(message = "{validation.not-blank}") String dataType,
            String description
    ) {
    }
}
