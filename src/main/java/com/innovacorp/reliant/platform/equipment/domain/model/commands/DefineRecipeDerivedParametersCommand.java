package com.innovacorp.reliant.platform.equipment.domain.model.commands;

import java.util.List;

/** Replaces the derived parameters of a DRAFT recipe. */
public record DefineRecipeDerivedParametersCommand(Long recipeId, List<DerivedParameterItem> derivedParameters) {

    public record DerivedParameterItem(String name, String leftParameter, String operator, String rightParameter, String unitSymbol) {
    }
}
