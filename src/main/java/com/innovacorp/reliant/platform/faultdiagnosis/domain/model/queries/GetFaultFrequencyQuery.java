package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries;

import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

/** Fault frequency by HVOF system, parameter and band in a period (US38). Null bounds mean open-ended. */
public record GetFaultFrequencyQuery(OrganizationId organizationId, Long fromEpochMillis, Long toEpochMillis) {
}
