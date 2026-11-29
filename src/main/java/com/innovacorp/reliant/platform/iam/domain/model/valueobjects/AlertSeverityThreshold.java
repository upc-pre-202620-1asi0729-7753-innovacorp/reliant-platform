package com.innovacorp.reliant.platform.iam.domain.model.valueobjects;

/** Minimum severity of the alerts a user wants to receive. WARNING includes CRITICAL. */
public enum AlertSeverityThreshold {
    WARNING, CRITICAL;

    public static AlertSeverityThreshold fromString(String value) {
        try {
            return AlertSeverityThreshold.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.alert-severity.invalid");
        }
    }

    /** @return true when an alert of the given severity passes this threshold. */
    public boolean accepts(String severity) {
        if (this == WARNING) return true;
        return "CRITICAL".equalsIgnoreCase(severity);
    }
}
