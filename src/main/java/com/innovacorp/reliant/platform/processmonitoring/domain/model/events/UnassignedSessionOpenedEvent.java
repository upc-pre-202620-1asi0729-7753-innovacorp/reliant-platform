package com.innovacorp.reliant.platform.processmonitoring.domain.model.events;

/** Raised when telemetry arrives for an HVOF system without an active session and an UNASSIGNED session is opened for it (US57). */
public record UnassignedSessionOpenedEvent(Long spraySessionId, Long organizationId, Long hvofSystemId) {
}
