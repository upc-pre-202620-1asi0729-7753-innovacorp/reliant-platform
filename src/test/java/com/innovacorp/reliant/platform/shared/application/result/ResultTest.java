package com.innovacorp.reliant.platform.shared.application.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void mapTransformsOnlyASuccess() {
        Result<Integer, ApplicationError> success = Result.success(20);
        Result<Integer, ApplicationError> failure = Result.failure(ApplicationError.notFound("recipe", "12"));

        assertEquals(Result.success(40), success.map(value -> value * 2));
        assertTrue(failure.map(value -> value * 2).isFailure());
    }

    @Test
    void flatMapChainsAndShortCircuitsOnFailure() {
        Result<Integer, ApplicationError> success = Result.success(1);
        var chained = success.flatMap(value -> Result.<String, ApplicationError>success("session-" + value));

        assertEquals("session-1", chained.getOrElse("none"));
        assertEquals("none", Result.<Integer, ApplicationError>failure(ApplicationError.conflict("recipe", "12"))
                .flatMap(value -> Result.<String, ApplicationError>success("never"))
                .getOrElse("none"));
    }

    @Test
    void recoverTurnsAFailureIntoAFallback() {
        Result<Integer, ApplicationError> failure = Result.failure(ApplicationError.unexpected("test", "boom"));

        assertEquals(Result.success(0), failure.recover(error -> Result.success(0)));
        assertTrue(failure.toOptional().isEmpty());
    }

    @Test
    void applicationErrorCodesFollowTheSuffixConvention() {
        assertEquals("HVOF-SYSTEM_NOT_FOUND", ApplicationError.notFound("hvof-system", "7").code());
        assertEquals("CUSTOMER_CONFLICT", ApplicationError.conflict("customer", "20100047218").code());
        assertEquals("VALIDATION_ERROR", ApplicationError.validationError("ruc", "validation.ruc.format").code());
        assertEquals("BUSINESS_RULE_VIOLATION", ApplicationError.businessRuleViolation("session-status", "not active").code());
    }
}
