package com.innovacorp.reliant.platform.processmonitoring.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.RecipeMismatchDetectedEvent;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.RecipeMismatchDetectedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Translates the internal {@link RecipeMismatchDetectedEvent} into its integration event. */
@Service("processMonitoringRecipeMismatchDetectedEventHandler")
public class RecipeMismatchDetectedEventHandler {
    private final ApplicationEventPublisher applicationEventPublisher;

    public RecipeMismatchDetectedEventHandler(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    public void on(RecipeMismatchDetectedEvent event) {
        applicationEventPublisher.publishEvent(new RecipeMismatchDetectedIntegrationEvent(event.spraySessionId(), event.organizationId(), event.hvofSystemId(),
                event.expectedRecipeNumber(), event.receivedRecipeNumber(), event.reason()));
    }
}
