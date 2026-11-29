package com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "SpraySessionResponse")
public record SpraySessionResource(Long id, Long hvofSystemId,
                                   @Schema(description = "null while the session is UNASSIGNED") Long recuperationId,
                                   Long operatorId,
                                   @Schema(description = "0 while the session is UNASSIGNED") Integer recipeNumber,
                                   Instant startedAt, Instant endedAt,
                                   String timeZone,
                                   @Schema(example = "active", allowableValues = {"unassigned", "active", "completed", "aborted", "interrupted"}) String status,
                                   String abortReason,
                                   @Schema(description = "Whether the recipe number reported by the controller matched the session recipe (US56)", example = "VERIFIED",
                                           allowableValues = {"PENDING", "VERIFIED", "MISMATCH"}) String recipeVerification,
                                   @Schema(description = "true when the recipe does not apply to the component type of the recuperation (US56)") boolean recipeApplicabilityWarning,
                                   @Schema(description = "Start of the pass being sprayed right now, when the SPRAY_ACTIVE tag is on (US57)") Instant currentPassStartedAt) {
}
