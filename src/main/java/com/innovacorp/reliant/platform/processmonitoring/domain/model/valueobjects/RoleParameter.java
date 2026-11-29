package com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects;

/**
 * Parameter names reserved for controller tags with a role (see Equipment's TagRole). The telemetry client sends them
 * with the same name the role has in lower case; the platform interprets them instead of classifying them.
 */
public final class RoleParameter {
    public static final String RECIPE_NUMBER = "recipe_number";
    public static final String SPRAY_ACTIVE = "spray_active";

    private RoleParameter() {
    }

    public static boolean isRole(String parameter) {
        return RECIPE_NUMBER.equals(parameter) || SPRAY_ACTIVE.equals(parameter);
    }
}
