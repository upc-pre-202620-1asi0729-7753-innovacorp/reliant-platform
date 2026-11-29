package com.innovacorp.reliant.platform.processmonitoring.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.UnassignedSessionOpenedEvent;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.UnassignedSpraySessionOpenedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Translates the internal {@link UnassignedSessionOpenedEvent} into its integration event. */
@Service("processMonitoringUnassignedSessionOpenedEventHandler")
public class UnassignedSessionOpenedEventHandler {
    private final ApplicationEventPublisher applicationEventPublisher;

    public UnassignedSessionOpenedEventHandler(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    public void on(UnassignedSessionOpenedEvent event) {
        applicationEventPublisher.publishEvent(new UnassignedSpraySessionOpenedIntegrationEvent(event.spraySessionId(), event.organizationId(), event.hvofSystemId()));
    }
}
