package com.innovacorp.reliant.platform.processmonitoring.interfaces.events;

/** Integration event: telemetry arrived with no active session and an UNASSIGNED session now holds it (US57). */
public record UnassignedSpraySessionOpenedIntegrationEvent(Long spraySessionId, Long organizationId, Long hvofSystemId) {
}
