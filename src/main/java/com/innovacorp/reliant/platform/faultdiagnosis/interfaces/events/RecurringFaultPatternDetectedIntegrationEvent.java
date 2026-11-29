package com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events;

/** Integration event: the same parameter of the same HVOF system accumulated the configured number of cases in the period (US29, US32). */
public record RecurringFaultPatternDetectedIntegrationEvent(Long faultCaseId, Long organizationId, Long hvofSystemId, String parameter, String band,
                                                            int occurrencesInPeriod, int periodDays) {
}
