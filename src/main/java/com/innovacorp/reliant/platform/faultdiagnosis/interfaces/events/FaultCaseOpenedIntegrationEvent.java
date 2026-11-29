package com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events;

/**
 * Integration event: a fault case was opened from an out-of-band reading. Published language of Fault Diagnosis;
 * Notifications turns SHUTDOWN cases into CRITICAL alerts (US32).
 */
public record FaultCaseOpenedIntegrationEvent(Long faultCaseId, Long organizationId, Long spraySessionId, Long hvofSystemId, String parameter, String band,
                                              double value, long epochMillis, String probableCause, String recommendedAction, boolean recurring,
                                              int occurrencesInPeriod) {
}
