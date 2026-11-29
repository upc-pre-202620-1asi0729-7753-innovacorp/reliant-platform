package com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(name = "AssignSpraySessionRequest", example = "{\"recuperationId\": 1, \"recipeNumber\": 12}")
public record AssignSpraySessionResource(
        @NotNull(message = "{validation.not-blank}") @Positive(message = "{validation.positive}") Long recuperationId,
        @NotNull(message = "{validation.not-blank}") @Positive(message = "{validation.positive}") Integer recipeNumber
) {
}
