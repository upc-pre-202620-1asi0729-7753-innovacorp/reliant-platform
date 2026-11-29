package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events;

/** Raised when a fault case is persisted as OPEN. Translated into {@code FaultCaseOpenedIntegrationEvent} for other contexts (Notifications). */
public record FaultCaseOpenedEvent(Long faultCaseId, Long organizationId, Long spraySessionId, Long hvofSystemId, String parameter, String band, double value,
                                   long epochMillis, String probableCause, String recommendedAction, boolean recurring, int occurrencesInPeriod) {
}
