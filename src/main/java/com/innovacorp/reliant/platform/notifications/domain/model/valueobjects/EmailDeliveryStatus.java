package com.innovacorp.reliant.platform.notifications.domain.model.valueobjects;

/** Outcome of the e-mail channel for an alert (US51): nobody asked for it, sent, or the provider failed and the alert stays in the platform. */
public enum EmailDeliveryStatus {
    NOT_REQUESTED, SENT, FAILED
}
