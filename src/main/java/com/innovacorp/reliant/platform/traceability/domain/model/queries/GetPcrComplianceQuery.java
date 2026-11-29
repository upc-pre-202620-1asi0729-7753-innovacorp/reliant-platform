package com.innovacorp.reliant.platform.traceability.domain.model.queries;

import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrComplianceGrouping;

import java.time.LocalDate;

/** PCR compliance of the field returns visible to an organization (supplier: its customers; asset owner: its linked customers) (US42). */
public record GetPcrComplianceQuery(Long organizationId, boolean assetOwner, PcrComplianceGrouping groupBy, LocalDate from, LocalDate to) {
}
