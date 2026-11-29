package com.innovacorp.reliant.platform.notifications.domain.model.valueobjects;

/** GENERATED → ATTENDED by a user (US34). A CRITICAL alert nobody attends in time becomes ESCALATED to the administrators. */
public enum AlertStatus {
    GENERATED, ATTENDED, ESCALATED;

    public static AlertStatus fromString(String value) {
        try {
            return AlertStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.alert-status.invalid");
        }
    }
}
