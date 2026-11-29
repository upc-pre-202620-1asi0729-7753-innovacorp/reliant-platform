package com.innovacorp.reliant.platform.equipment.domain.model.valueobjects;

/** Lifecycle of a controller tag inside Reliant: imported from the catalog, then confirmed as a process parameter or ignored. */
public enum TagMappingStatus {
    DISCOVERED, MAPPED, IGNORED;

    public static TagMappingStatus fromString(String value) {
        try {
            return TagMappingStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.tag-mapping-status.invalid");
        }
    }
}
