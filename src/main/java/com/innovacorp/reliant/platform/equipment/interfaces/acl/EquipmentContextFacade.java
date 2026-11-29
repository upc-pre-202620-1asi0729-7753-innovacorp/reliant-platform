package com.innovacorp.reliant.platform.equipment.interfaces.acl;

import java.util.List;

/**
 * ACL facade that exposes Equipment capabilities to other bounded contexts.
 */
public interface EquipmentContextFacade {
    /** @return the owning organization id of the HVOF system, or 0L when it does not exist. */
    Long fetchHvofSystemOrganizationId(Long hvofSystemId);

    /** @return the parameters of the ACTIVE recipe with that number, or an empty list when none is active. */
    List<RecipeBandSnapshot> fetchActiveRecipeBands(Long hvofSystemId, Integer recipeNumber);

    /** @return the operational status of the HVOF system (ACTIVE, MAINTENANCE, OUT_OF_SERVICE), or an empty string when it does not exist. */
    String fetchHvofSystemStatus(Long hvofSystemId);

    /** @return the component types the ACTIVE recipe with that number applies to; empty when the recipe fits any component or is not active. */
    List<String> fetchActiveRecipeApplicableComponentTypes(Long hvofSystemId, Integer recipeNumber);

    /** @return the derived parameters of the ACTIVE recipe with that number, or an empty list. */
    List<DerivedParameterSnapshot> fetchActiveRecipeDerivedParameters(Long hvofSystemId, Integer recipeNumber);
}
