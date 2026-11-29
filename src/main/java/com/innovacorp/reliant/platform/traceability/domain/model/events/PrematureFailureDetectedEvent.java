package com.innovacorp.reliant.platform.traceability.domain.model.events;

import java.util.List;

/**
 * Raised when a field return achieves fewer hours than the PCR target (US40, US43). Carries the recuperation and the
 * spray sessions that produced the coating, so the supplier can correlate the failure with its origin.
 */
public record PrematureFailureDetectedEvent(Long fieldReturnId, Long componentId, Long recuperationId, Long supplierOrganizationId,
                                            Long assetOwnerOrganizationId, Integer serviceLifeHours, Integer pcrTargetHours,
                                            List<Long> originSpraySessionIds) {
}
