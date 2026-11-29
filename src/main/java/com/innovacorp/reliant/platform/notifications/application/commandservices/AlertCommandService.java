package com.innovacorp.reliant.platform.notifications.application.commandservices;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.AttendAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.EscalateOverdueAlertsCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

import java.util.Optional;

public interface AlertCommandService {
    /** @return the alert, or empty when an equivalent alert is still pending (deduplicated). */
    Optional<Alert> handle(RaiseAlertCommand command);

    Result<Alert, ApplicationError> handle(AttendAlertCommand command);

    /** @return how many alerts were escalated. */
    int handle(EscalateOverdueAlertsCommand command);
}
