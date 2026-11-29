package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.traceability.interfaces.events.PrematureFailureDetectedIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** US40 scenario 2 / US43 scenario 1: the supplier that recovered the component is alerted, with the recuperation and origin sessions. */
@Service("notificationsPrematureFailureDetectedIntegrationEventHandler")
public class PrematureFailureDetectedIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(PrematureFailureDetectedIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public PrematureFailureDetectedIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(PrematureFailureDetectedIntegrationEvent event) {
        try {
            var sessions = event.originSpraySessionIds().isEmpty() ? "no sessions linked" : "origin sessions " + event.originSpraySessionIds();
            var message = "Component %d returned after %d h against a PCR target of %d h (field return %d, recuperation %d, %s)".formatted(event.componentId(),
                    event.serviceLifeHours(), event.pcrTargetHours(), event.fieldReturnId(), event.recuperationId(), sessions);
            var firstSession = event.originSpraySessionIds().isEmpty() ? null : event.originSpraySessionIds().getFirst();
            alertCommandService.handle(new RaiseAlertCommand(event.supplierOrganizationId(), "PREMATURE_FAILURE", "CRITICAL", "Premature failure of component " + event.componentId(),
                    message, null, firstSession, null, null, event.serviceLifeHours() == null ? null : event.serviceLifeHours().doubleValue(), "field-return:" + event.fieldReturnId()));
        } catch (Exception e) {
            LOGGER.error("Alert for premature failure (field return {}) failed: {}", event.fieldReturnId(), e.getMessage());
        }
    }
}
