package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(name = "DerivedParameter", example = "{\"name\": \"oxygen_fuel_ratio\", \"leftParameter\": \"oxygen_flow\", \"operator\": \"/\", \"rightParameter\": \"fuel_flow\", \"unitSymbol\": \"\"}")
public record DerivedParameterResource(
        @NotBlank(message = "{validation.not-blank}") @Schema(example = "oxygen_fuel_ratio") String name,
        @NotBlank(message = "{validation.not-blank}") @Schema(example = "oxygen_flow") String leftParameter,
        @NotBlank(message = "{validation.not-blank}") @Pattern(regexp = "[+\\-*/]") @Schema(example = "/", allowableValues = {"+", "-", "*", "/"}) String operator,
        @NotBlank(message = "{validation.not-blank}") @Schema(example = "fuel_flow") String rightParameter,
        @Schema(example = "") String unitSymbol
) {
}
