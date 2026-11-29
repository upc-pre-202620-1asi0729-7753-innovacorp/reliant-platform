package com.innovacorp.reliant.platform.equipment.domain.model.valueobjects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DerivedParameterTest {

    @Test
    void evaluatesTheFourOperatorsAndGuardsDivisionByZero() {
        assertEquals(2.0, new DerivedParameter("ratio", "oxygen_flow", "/", "fuel_flow", "").evaluate(400, 200));
        assertEquals(600.0, new DerivedParameter("total", "oxygen_flow", "+", "fuel_flow", "lpm").evaluate(400, 200));
        assertEquals(200.0, new DerivedParameter("delta", "oxygen_flow", "-", "fuel_flow", "lpm").evaluate(400, 200));
        assertEquals(80000.0, new DerivedParameter("product", "oxygen_flow", "*", "fuel_flow", "").evaluate(400, 200));
        assertTrue(Double.isNaN(new DerivedParameter("ratio", "oxygen_flow", "/", "fuel_flow", "").evaluate(400, 0)));
    }

    @Test
    void invalidOperatorThrowsBundleKey() {
        var exception = assertThrows(IllegalArgumentException.class, () -> new DerivedParameter("ratio", "oxygen_flow", "%", "fuel_flow", ""));
        assertEquals("validation.derived-parameter.operator.invalid", exception.getMessage());
    }
}
