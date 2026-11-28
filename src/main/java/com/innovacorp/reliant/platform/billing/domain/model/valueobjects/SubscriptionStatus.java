package com.innovacorp.reliant.platform.billing.domain.model.valueobjects;

public enum SubscriptionStatus {
    ACTIVE,
    EXPIRED,
    CANCELLED;

    public static SubscriptionStatus fromString(String value) {
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("validation.subscription-status.invalid");
        }
    }
}
