package com.innovacorp.reliant.platform.notifications.domain.model.valueobjects;

/** WARNING: act while the run continues; CRITICAL: intervene now (shutdown band, critical fault, recurring pattern, premature failure). */
public enum AlertSeverity {
    WARNING, CRITICAL;

    public static AlertSeverity fromString(String value) {
        try {
            return AlertSeverity.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.alert-severity.invalid");
        }
    }
}
