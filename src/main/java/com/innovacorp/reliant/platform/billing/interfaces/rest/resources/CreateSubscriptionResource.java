package com.innovacorp.reliant.platform.billing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/**
 * The organization is never part of the request: it comes from the authenticated user.
 */
@Schema(name = "CreateSubscriptionRequest", example = "{\"planId\": 1, \"startDate\": \"2026-11-27\", \"endDate\": \"2027-11-27\"}")
public record CreateSubscriptionResource(
        @NotNull(message = "{validation.not-null}") @Positive(message = "{validation.positive}") Long planId,
        @NotNull(message = "{validation.not-null}") LocalDate startDate,
        @NotNull(message = "{validation.not-null}") LocalDate endDate
) {
}
