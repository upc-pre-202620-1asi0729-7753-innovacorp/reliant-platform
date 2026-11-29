package com.innovacorp.reliant.platform.traceability.interfaces.events;

import java.util.List;

/**
 * Integration event: a component recovered by the supplier failed before reaching its PCR target (US40, US43).
 * Notifications alerts the supplier's quality engineers with the recuperation and the origin spray sessions.
 */
public record PrematureFailureDetectedIntegrationEvent(Long fieldReturnId, Long componentId, Long recuperationId, Long supplierOrganizationId,
                                                       Long assetOwnerOrganizationId, Integer serviceLifeHours, Integer pcrTargetHours,
                                                       List<Long> originSpraySessionIds) {
}
