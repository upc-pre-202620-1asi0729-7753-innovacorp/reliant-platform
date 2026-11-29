package com.innovacorp.reliant.platform.notifications.domain.model.commands;

/**
 * Raises an alert for an organization. {@code dedupeKey} identifies the situation (session + parameter + severity, fault
 * case id, ...): while an alert with the same key is still GENERATED, a second one is not raised (US31 scenario 3).
 */
public record RaiseAlertCommand(Long organizationId, String kind, String severity, String title, String message, Long hvofSystemId, Long spraySessionId,
                                Long faultCaseId, String parameter, Double value, String dedupeKey) {
}
