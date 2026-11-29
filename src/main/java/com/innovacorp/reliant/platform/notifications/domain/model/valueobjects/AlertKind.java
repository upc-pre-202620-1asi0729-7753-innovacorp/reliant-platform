package com.innovacorp.reliant.platform.notifications.domain.model.valueobjects;

/** What happened. The web application localizes the alert from the kind and the structured fields. */
public enum AlertKind {
    PARAMETER_DEVIATION, CRITICAL_FAULT, RECURRING_PATTERN, RECIPE_MISMATCH, UNASSIGNED_SESSION, PREMATURE_FAILURE
}
