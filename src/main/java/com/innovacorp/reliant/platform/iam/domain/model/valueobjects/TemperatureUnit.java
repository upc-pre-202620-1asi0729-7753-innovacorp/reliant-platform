package com.innovacorp.reliant.platform.iam.domain.model.valueobjects;

/** Temperature unit preferred by a user when readings are displayed. */
public enum TemperatureUnit {
    CELSIUS, FAHRENHEIT;

    public static TemperatureUnit fromString(String value) {
        try {
            return TemperatureUnit.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.temperature-unit.invalid");
        }
    }
}
