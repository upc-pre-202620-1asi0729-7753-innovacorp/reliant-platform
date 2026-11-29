package com.innovacorp.reliant.platform.processmonitoring.interfaces.events;

/**
 * Integration event: the recipe of a running session does not correspond to the component or to the recipe loaded in
 * the controller (US56). Notifications turns it into a WARNING alert for the operator and the operation supervisor.
 */
public record RecipeMismatchDetectedIntegrationEvent(Long spraySessionId, Long organizationId, Long hvofSystemId, Integer expectedRecipeNumber,
                                                     Integer receivedRecipeNumber, String reason) {
}
