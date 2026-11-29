package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.OutOfBandReadingIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * US31: a WARNING reading raises a WARNING alert, a SHUTDOWN reading a CRITICAL one. While the same parameter of the
 * same session stays in the same band, the pending alert is reused (scenario 3): the dedupe key is session + parameter + band.
 */
@Service("notificationsOutOfBandReadingIntegrationEventHandler")
public class OutOfBandReadingIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(OutOfBandReadingIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public OutOfBandReadingIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(OutOfBandReadingIntegrationEvent event) {
        try {
            var critical = "SHUTDOWN".equalsIgnoreCase(event.band());
            var severity = critical ? "CRITICAL" : "WARNING";
            var title = (critical ? "Shutdown band: " : "Warning band: ") + event.parameter();
            var message = "%s = %s %s fell in the %s band of session %d".formatted(event.parameter(), event.value(), event.unitSymbol(), event.band().toLowerCase(), event.spraySessionId());
            alertCommandService.handle(new RaiseAlertCommand(event.organizationId(), "PARAMETER_DEVIATION", severity, title, message, event.hvofSystemId(),
                    event.spraySessionId(), null, event.parameter(), event.value(), "deviation:" + event.spraySessionId() + ":" + event.parameter() + ":" + event.band()));
        } catch (Exception e) {
            LOGGER.error("Alert for out-of-band reading of session {} failed: {}", event.spraySessionId(), e.getMessage());
        }
    }
}
