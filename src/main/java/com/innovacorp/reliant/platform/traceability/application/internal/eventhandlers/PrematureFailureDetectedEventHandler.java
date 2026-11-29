package com.innovacorp.reliant.platform.traceability.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.traceability.domain.model.events.PrematureFailureDetectedEvent;
import com.innovacorp.reliant.platform.traceability.interfaces.events.PrematureFailureDetectedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Translates the internal {@link PrematureFailureDetectedEvent} into its integration event. */
@Service("traceabilityPrematureFailureDetectedEventHandler")
public class PrematureFailureDetectedEventHandler {
    private final ApplicationEventPublisher applicationEventPublisher;

    public PrematureFailureDetectedEventHandler(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    public void on(PrematureFailureDetectedEvent event) {
        applicationEventPublisher.publishEvent(new PrematureFailureDetectedIntegrationEvent(event.fieldReturnId(), event.componentId(), event.recuperationId(),
                event.supplierOrganizationId(), event.assetOwnerOrganizationId(), event.serviceLifeHours(), event.pcrTargetHours(), event.originSpraySessionIds()));
    }
}
