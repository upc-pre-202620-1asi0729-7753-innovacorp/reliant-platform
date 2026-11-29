package com.innovacorp.reliant.platform.faultdiagnosis.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.FaultCaseOpenedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events.FaultCaseOpenedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Translates the internal {@link FaultCaseOpenedEvent} into its integration event. */
@Service("faultDiagnosisFaultCaseOpenedEventHandler")
public class FaultCaseOpenedEventHandler {
    private final ApplicationEventPublisher applicationEventPublisher;

    public FaultCaseOpenedEventHandler(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    public void on(FaultCaseOpenedEvent event) {
        applicationEventPublisher.publishEvent(new FaultCaseOpenedIntegrationEvent(event.faultCaseId(), event.organizationId(), event.spraySessionId(),
                event.hvofSystemId(), event.parameter(), event.band(), event.value(), event.epochMillis(), event.probableCause(), event.recommendedAction(),
                event.recurring(), event.occurrencesInPeriod()));
    }
}
