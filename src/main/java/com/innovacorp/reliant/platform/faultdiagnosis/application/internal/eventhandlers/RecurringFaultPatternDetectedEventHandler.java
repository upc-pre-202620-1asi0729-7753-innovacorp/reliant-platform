package com.innovacorp.reliant.platform.faultdiagnosis.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.RecurringFaultPatternDetectedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events.RecurringFaultPatternDetectedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Translates the internal {@link RecurringFaultPatternDetectedEvent} into its integration event. */
@Service("faultDiagnosisRecurringFaultPatternDetectedEventHandler")
public class RecurringFaultPatternDetectedEventHandler {
    private final ApplicationEventPublisher applicationEventPublisher;

    public RecurringFaultPatternDetectedEventHandler(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    public void on(RecurringFaultPatternDetectedEvent event) {
        applicationEventPublisher.publishEvent(new RecurringFaultPatternDetectedIntegrationEvent(event.faultCaseId(), event.organizationId(), event.hvofSystemId(),
                event.parameter(), event.band(), event.occurrencesInPeriod(), event.periodDays()));
    }
}
