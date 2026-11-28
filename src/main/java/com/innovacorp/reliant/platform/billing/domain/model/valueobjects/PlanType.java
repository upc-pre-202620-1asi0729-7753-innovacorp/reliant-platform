package com.innovacorp.reliant.platform.billing.domain.model.valueobjects;

/**
 * Which segment a plan serves: OPERATOR for recuperation suppliers (they monitor HVOF systems),
 * ASSET_OWNER for mining companies (they track their components).
 */
public enum PlanType {
    OPERATOR,
    ASSET_OWNER;

    public static PlanType fromString(String value) {
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("validation.plan-type.invalid");
        }
    }

    /** The plan type an organization may subscribe to, given the organization type published by iam. */
    public static PlanType forOrganizationType(String organizationType) {
        return "ASSET_OWNER".equals(organizationType) ? ASSET_OWNER : OPERATOR;
    }
}
