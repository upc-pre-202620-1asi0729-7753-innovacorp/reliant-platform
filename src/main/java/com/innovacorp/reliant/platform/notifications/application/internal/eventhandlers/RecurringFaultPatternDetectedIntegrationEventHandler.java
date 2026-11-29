package com.innovacorp.reliant.platform.notifications.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.faultdiagnosis.interfaces.events.RecurringFaultPatternDetectedIntegrationEvent;
import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** US32 scenario 2: a recurring pattern raises a CRITICAL alert with the parameter (part) and the occurrences in the period. */
@Service("notificationsRecurringFaultPatternDetectedIntegrationEventHandler")
public class RecurringFaultPatternDetectedIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(RecurringFaultPatternDetectedIntegrationEventHandler.class);
    private final AlertCommandService alertCommandService;

    public RecurringFaultPatternDetectedIntegrationEventHandler(AlertCommandService alertCommandService) {
        this.alertCommandService = alertCommandService;
    }

    @EventListener
    public void on(RecurringFaultPatternDetectedIntegrationEvent event) {
        try {
            var title = "Recurring pattern: " + event.parameter();
            var message = "%d %s cases on %s of HVOF system %d in the last %d days (case %d reached the threshold)".formatted(event.occurrencesInPeriod(),
                    event.band().toLowerCase(), event.parameter(), event.hvofSystemId(), event.periodDays(), event.faultCaseId());
            alertCommandService.handle(new RaiseAlertCommand(event.organizationId(), "RECURRING_PATTERN", "CRITICAL", title, message, event.hvofSystemId(),
                    null, event.faultCaseId(), event.parameter(), (double) event.occurrencesInPeriod(), "pattern:" + event.hvofSystemId() + ":" + event.parameter() + ":" + event.band()));
        } catch (Exception e) {
            LOGGER.error("Alert for recurring pattern on {} failed: {}", event.parameter(), e.getMessage());
        }
    }
}
