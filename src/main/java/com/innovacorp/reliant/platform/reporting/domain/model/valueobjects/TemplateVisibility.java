package com.innovacorp.reliant.platform.reporting.domain.model.valueobjects;

/**
 * Who in the organization can use a template to generate reports (US61): only the owner (PRIVATE), everybody in the
 * organization (ORGANIZATION) or the owner plus the users it was shared with (SHARED). Editing stays with the owner.
 */
public enum TemplateVisibility {
    PRIVATE, ORGANIZATION, SHARED;

    public static TemplateVisibility fromString(String value) {
        try {
            return TemplateVisibility.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("validation.template-visibility.invalid");
        }
    }
}
