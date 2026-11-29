package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.RecipeMismatchDetectedIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** US56: the recipe of a session does not correspond to the component or to the controller's recipe → WARNING alert for the operator and supervisor. */
@Service("notificationsRecipeMismatchDetectedIntegrationEventHandler")
public class RecipeMismatchDetectedIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecipeMismatchDetectedIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public RecipeMismatchDetectedIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(RecipeMismatchDetectedIntegrationEvent event) {
        try {
            var controllerDiffers = "CONTROLLER_RECIPE_DIFFERS".equals(event.reason());
            var title = controllerDiffers ? "Controller recipe differs from the session recipe" : "Recipe not applicable to the component";
            var message = controllerDiffers
                    ? "Session %d was started with recipe %d but the controller reports recipe %d".formatted(event.spraySessionId(), event.expectedRecipeNumber(), event.receivedRecipeNumber())
                    : "Recipe %d of session %d does not apply to the component type of the recuperation".formatted(event.expectedRecipeNumber(), event.spraySessionId());
            alertCommandService.handle(new RaiseAlertCommand(event.organizationId(), "RECIPE_MISMATCH", "WARNING", title, message, event.hvofSystemId(),
                    event.spraySessionId(), null, "recipe_number", event.receivedRecipeNumber() == null ? null : event.receivedRecipeNumber().doubleValue(),
                    "recipe-mismatch:" + event.spraySessionId() + ":" + event.reason()));
        } catch (Exception e) {
            LOGGER.error("Alert for recipe mismatch of session {} failed: {}", event.spraySessionId(), e.getMessage());
        }
    }
}
