package com.innovacorp.reliant.platform.traceability.domain.model.valueobjects;

/** How the PCR compliance report is grouped (US42). */
public enum PcrComplianceGrouping {
    SUPPLIER, MACHINE_MODEL, COMPONENT_TYPE;

    public static PcrComplianceGrouping fromString(String value) {
        if (value == null || value.isBlank()) return SUPPLIER;
        try {
            return PcrComplianceGrouping.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("validation.pcr-compliance-grouping.invalid");
        }
    }
}
