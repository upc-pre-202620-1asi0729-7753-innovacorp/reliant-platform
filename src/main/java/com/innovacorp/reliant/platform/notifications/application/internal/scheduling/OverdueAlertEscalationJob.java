package com.innovacorp.reliant.platform.notifications.application.internal.scheduling;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.EscalateOverdueAlertsCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** US34 scenario 2: every few minutes, CRITICAL alerts still GENERATED after the configured time are escalated to the administrators. */
@Service
public class OverdueAlertEscalationJob {
    private static final Logger LOGGER = LoggerFactory.getLogger(OverdueAlertEscalationJob.class);
    private final AlertCommandService alertCommandService;
    private final int escalationMinutes;

    public OverdueAlertEscalationJob(AlertCommandService alertCommandService, @Value("${notifications.escalation-minutes:30}") int escalationMinutes) {
        this.alertCommandService = alertCommandService;
        this.escalationMinutes = escalationMinutes;
    }

    @Scheduled(fixedDelayString = "${notifications.escalation-check-millis:300000}", initialDelayString = "60000")
    public void escalateOverdueAlerts() {
        try {
            int escalated = alertCommandService.handle(new EscalateOverdueAlertsCommand(escalationMinutes));
            if (escalated > 0) LOGGER.info("{} critical alert(s) escalated after {} minutes without attention", escalated, escalationMinutes);
        } catch (Exception e) {
            LOGGER.error("Alert escalation failed: {}", e.getMessage());
        }
    }
}
