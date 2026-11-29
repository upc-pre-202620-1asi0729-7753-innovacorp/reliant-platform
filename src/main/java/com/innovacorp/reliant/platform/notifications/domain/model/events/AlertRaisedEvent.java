package com.innovacorp.reliant.platform.notifications.domain.model.events;

/** Internal: an alert was persisted. The e-mail channel reacts to it. */
public record AlertRaisedEvent(Long alertId, Long organizationId, String kind, String severity) {
}
