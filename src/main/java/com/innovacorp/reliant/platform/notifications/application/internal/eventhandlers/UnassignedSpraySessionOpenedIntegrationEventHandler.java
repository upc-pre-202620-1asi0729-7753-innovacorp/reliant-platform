package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.UnassignedSpraySessionOpenedIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** US57 scenario 2: telemetry arrived without an active session; the operation supervisor is told to assign the session. */
@Service("notificationsUnassignedSpraySessionOpenedIntegrationEventHandler")
public class UnassignedSpraySessionOpenedIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(UnassignedSpraySessionOpenedIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public UnassignedSpraySessionOpenedIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(UnassignedSpraySessionOpenedIntegrationEvent event) {
        try {
            alertCommandService.handle(new RaiseAlertCommand(event.organizationId(), "UNASSIGNED_SESSION", "WARNING", "Telemetry without an active session",
                    "HVOF system %d is sending readings with no active session; session %d holds them until it is assigned to a recuperation".formatted(event.hvofSystemId(), event.spraySessionId()),
                    event.hvofSystemId(), event.spraySessionId(), null, null, null, "unassigned:" + event.spraySessionId()));
        } catch (Exception e) {
            LOGGER.error("Alert for unassigned session {} failed: {}", event.spraySessionId(), e.getMessage());
        }
    }
}
