package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events;

/** Raised when the case that reaches the recurrence threshold is opened (US29). */
public record RecurringFaultPatternDetectedEvent(Long faultCaseId, Long organizationId, Long hvofSystemId, String parameter, String band,
                                                 int occurrencesInPeriod, int periodDays) {
}
