package com.innovacorp.reliant.platform.processmonitoring.domain.model.queries;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.HvofSystemId;

import java.time.Instant;

/** Session history of an HVOF system, optionally limited to a period (US24). */
public record GetAllSpraySessionsByHvofSystemIdQuery(HvofSystemId hvofSystemId, Instant from, Instant to) {
}
