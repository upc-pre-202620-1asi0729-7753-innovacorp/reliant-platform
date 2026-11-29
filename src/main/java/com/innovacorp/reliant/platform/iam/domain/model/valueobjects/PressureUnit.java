package com.innovacorp.reliant.platform.iam.domain.model.valueobjects;

/** Pressure unit preferred by a user when readings are displayed. */
public enum PressureUnit {
    BAR, PSI;

    public static PressureUnit fromString(String value) {
        try {
            return PressureUnit.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.pressure-unit.invalid");
        }
    }
}
