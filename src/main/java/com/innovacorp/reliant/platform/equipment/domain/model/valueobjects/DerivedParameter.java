package com.innovacorp.reliant.platform.equipment.domain.model.valueobjects;

import java.util.Set;

/**
 * A parameter the platform computes from two measured parameters of the recipe (US55), for example
 * {@code oxygen_fuel_ratio = oxygen_flow / fuel_flow}. Stored with the recipe so every session derives it the same way.
 */
public record DerivedParameter(
        String name,
        String leftParameter,
        String operator,
        String rightParameter,
        String unitSymbol
) {
    private static final Set<String> OPERATORS = Set.of("+", "-", "*", "/");

    public DerivedParameter {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("validation.derived-parameter.name.blank");
        if (leftParameter == null || leftParameter.isBlank()) throw new IllegalArgumentException("validation.derived-parameter.operand.blank");
        if (rightParameter == null || rightParameter.isBlank()) throw new IllegalArgumentException("validation.derived-parameter.operand.blank");
        if (operator == null || !OPERATORS.contains(operator.trim())) throw new IllegalArgumentException("validation.derived-parameter.operator.invalid");
        name = name.trim();
        leftParameter = leftParameter.trim();
        operator = operator.trim();
        rightParameter = rightParameter.trim();
        unitSymbol = unitSymbol == null ? "" : unitSymbol.trim();
    }

    /** @return the derived value, or NaN when the operation is undefined (division by zero). */
    public double evaluate(double left, double right) {
        return switch (operator) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            default -> right == 0 ? Double.NaN : left / right;
        };
    }
}
