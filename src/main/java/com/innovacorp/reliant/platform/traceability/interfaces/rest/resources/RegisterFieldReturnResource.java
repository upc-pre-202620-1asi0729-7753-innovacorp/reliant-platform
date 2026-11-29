package com.innovacorp.reliant.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

@Schema(name = "RegisterFieldReturnRequest", example = "{\"hourmeterAtReturn\": 14250, \"returnedAt\": \"2026-11-20\", \"reason\": \"Premature wear on the chrome layer after 1,800 h\"}")
public record RegisterFieldReturnResource(
        @NotNull(message = "{validation.not-blank}") @PositiveOrZero(message = "{validation.positive}") Integer hourmeterAtReturn,
        LocalDate returnedAt,
        @NotBlank(message = "{validation.not-blank}") String reason
) {
}
