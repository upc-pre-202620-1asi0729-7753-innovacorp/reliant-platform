package com.innovacorp.reliant.platform.iam.domain.model.commands;

public record UpdateUserPreferencesCommand(
        Long userId,
        Long organizationId,
        String temperatureUnit,
        String pressureUnit,
        String flowUnit,
        boolean alertsInApp,
        boolean alertsByEmail,
        String minimumAlertSeverity
) {
}
