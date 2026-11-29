package com.innovacorp.reliant.platform.notifications.domain.model.commands;

/** Escalates CRITICAL alerts still GENERATED after {@code olderThanMinutes} (US34 scenario 2). */
public record EscalateOverdueAlertsCommand(int olderThanMinutes) {
}
