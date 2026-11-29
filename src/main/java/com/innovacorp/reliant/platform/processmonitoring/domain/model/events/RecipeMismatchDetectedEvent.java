package com.innovacorp.reliant.platform.processmonitoring.domain.model.events;

/**
 * Raised once per session when the recipe does not correspond to the work in progress (US56): either the recipe is
 * not applicable to the component of the recuperation (reason RECIPE_NOT_APPLICABLE_TO_COMPONENT) or the controller
 * reports a different recipe number than the one the session was started with (reason CONTROLLER_RECIPE_DIFFERS).
 */
public record RecipeMismatchDetectedEvent(Long spraySessionId, Long organizationId, Long hvofSystemId, Integer expectedRecipeNumber,
                                          Integer receivedRecipeNumber, String reason) {
}
