package com.innovacorp.reliant.platform.shared.interfaces.rest.transform;

import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ProblemDetailFromApplicationErrorAssemblerTest {

    @AfterEach
    void resetLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void localizesAValidationMessageKeyInSpanish() {
        LocaleContextHolder.setLocale(Locale.forLanguageTag("es"));

        var problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetailFromApplicationError(
                ApplicationError.validationError("Customer", "validation.ruc.format"));

        assertEquals(400, problem.getStatus());
        assertEquals("VALIDATION_ERROR", problem.getProperties().get("code"));
        assertEquals("El RUC debe tener exactamente 11 dígitos", problem.getProperties().get("details"));
        assertEquals("Validación fallida: El RUC debe tener exactamente 11 dígitos", problem.getDetail());
    }

    @Test
    void localizesAValidationMessageKeyInEnglishByDefault() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        var problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetailFromApplicationError(
                ApplicationError.validationError("Customer", "validation.ruc.format"));

        assertEquals("RUC must be exactly 11 digits", problem.getProperties().get("details"));
        assertEquals("Validation failed: RUC must be exactly 11 digits", problem.getDetail());
    }

    @Test
    void keepsRawDetailsThatAreNotBundleKeys() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        var problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetailFromApplicationError(
                ApplicationError.businessRuleViolation("session-status", "Only active sessions can be completed"));

        assertEquals(422, problem.getStatus());
        assertEquals("Only active sessions can be completed", problem.getProperties().get("details"));
        assertEquals("Business rule violation: Only active sessions can be completed", problem.getDetail());
    }

    @Test
    void mapsTheErrorCodeSuffixToTheHttpStatus() {
        LocaleContextHolder.setLocale(Locale.ENGLISH);

        var notFound = ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("fault-rule", "9"));
        var conflict = ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.conflict("customer", "20100047218"));

        assertEquals(404, notFound.getStatusCode().value());
        assertEquals("Fault rule 9 not found.", notFound.getBody().getDetail());
        assertEquals(409, conflict.getStatusCode().value());
        assertEquals("A customer with RUC 20100047218 already exists for your organization.", conflict.getBody().getDetail());
    }
}
