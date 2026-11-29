package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries;

import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

/** Groups (HVOF system, parameter, band) with at least {@code threshold} cases in the last {@code periodDays} (US29). */
public record GetRecurringPatternsQuery(OrganizationId organizationId, int periodDays, int threshold) {
}
