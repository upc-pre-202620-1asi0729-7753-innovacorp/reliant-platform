package com.innovacorp.reliant.platform.traceability.domain.model.valueobjects;

/** Result of comparing the service life achieved by a returned component with its PCR target (US40). */
public enum PcrOutcome {
    ACHIEVED, PREMATURE_FAILURE, NOT_EVALUABLE;

    public static PcrOutcome evaluate(Integer serviceLifeHours, Integer pcrTargetHours) {
        if (serviceLifeHours == null || pcrTargetHours == null || pcrTargetHours <= 0) return NOT_EVALUABLE;
        return serviceLifeHours >= pcrTargetHours ? ACHIEVED : PREMATURE_FAILURE;
    }
}
