package com.innovacorp.reliant.platform.equipment.domain.model.valueobjects;

/**
 * What a controller tag means to Reliant: an analog process reading, a status flag, the recipe number loaded in the
 * controller, the "spraying" flag that delimits passes, or something the platform does not use.
 */
public enum TagRole {
    ANALOG_READING, STATUS_FLAG, RECIPE_NUMBER, SPRAY_ACTIVE, OTHER;

    public static TagRole fromString(String value) {
        try {
            return TagRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.tag-role.invalid");
        }
    }

    /** Proposal made on import from the canonical type and the tag name (US10). */
    public static TagRole propose(CanonicalDataType type, String tagName) {
        var name = tagName == null ? "" : tagName.toLowerCase();
        if (name.contains("recipe") || name.contains("receta")) return RECIPE_NUMBER;
        if (type == CanonicalDataType.BOOLEAN) {
            return name.contains("spray") || name.contains("gun") || name.contains("fire") || name.contains("rociado") ? SPRAY_ACTIVE : STATUS_FLAG;
        }
        if (type == CanonicalDataType.REAL || type == CanonicalDataType.INTEGER) return ANALOG_READING;
        return OTHER;
    }
}
