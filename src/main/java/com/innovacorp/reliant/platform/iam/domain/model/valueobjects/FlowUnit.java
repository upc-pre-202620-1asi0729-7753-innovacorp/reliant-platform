package com.innovacorp.reliant.platform.iam.domain.model.valueobjects;

/** Gas flow unit preferred by a user when readings are displayed. */
public enum FlowUnit {
    LPM, SCFH;

    public static FlowUnit fromString(String value) {
        try {
            return FlowUnit.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.flow-unit.invalid");
        }
    }
}
