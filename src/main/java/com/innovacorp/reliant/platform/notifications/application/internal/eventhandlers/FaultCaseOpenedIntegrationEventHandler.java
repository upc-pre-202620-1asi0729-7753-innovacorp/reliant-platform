package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events.FaultCaseOpenedIntegrationEvent;
import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** US32 scenario 1: a fault case opened from the SHUTDOWN band raises a CRITICAL alert with the probable cause and recommended action. */
@Service("notificationsFaultCaseOpenedIntegrationEventHandler")
public class FaultCaseOpenedIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(FaultCaseOpenedIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public FaultCaseOpenedIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(FaultCaseOpenedIntegrationEvent event) {
        if (!"SHUTDOWN".equalsIgnoreCase(event.band())) return;
        try {
            var title = "Critical fault case: " + event.parameter();
            var message = "Case %d opened on session %d. Probable cause: %s. Recommended action: %s".formatted(event.faultCaseId(), event.spraySessionId(),
                    event.probableCause(), event.recommendedAction());
            alertCommandService.handle(new RaiseAlertCommand(event.organizationId(), "CRITICAL_FAULT", "CRITICAL", title, message, event.hvofSystemId(),
                    event.spraySessionId(), event.faultCaseId(), event.parameter(), event.value(), "fault-case:" + event.faultCaseId()));
        } catch (Exception e) {
            LOGGER.error("Alert for fault case {} failed: {}", event.faultCaseId(), e.getMessage());
        }
    }
}
