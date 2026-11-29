package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.notifications.domain.model.events.AlertRaisedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Internal handler of {@link AlertRaisedEvent}: audit trail of every alert. */
@Service("notificationsAlertRaisedEventHandler")
public class AlertRaisedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(AlertRaisedEventHandler.class);

    @EventListener
    public void on(AlertRaisedEvent event) {
        LOGGER.info("Alert {} ({} {}) raised for organization {}", event.alertId(), event.severity(), event.kind(), event.organizationId());
    }
}
