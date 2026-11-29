package com.innovacorp.reliant.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(name = "FieldReturnResponse")
public record FieldReturnResource(Long id, Long componentId, Long customerId, Long recuperationId, Long supplierOrganizationId, Long assetOwnerOrganizationId,
                                  LocalDate returnedAt, Integer hourmeterAtDelivery, Integer hourmeterAtReturn, Integer serviceLifeHours, Integer pcrTargetHours,
                                  @Schema(allowableValues = {"ACHIEVED", "PREMATURE_FAILURE", "NOT_EVALUABLE"}) String pcrOutcome, String reason,
                                  @Schema(description = "Spray sessions of the recuperation that produced the coating (US43)") List<Long> originSpraySessionIds) {
}
