package com.innovacorp.reliant.platform.iam.interfaces.rest.transform;

import com.innovacorp.reliant.platform.iam.domain.model.commands.UpdateUserPreferencesCommand;
import com.innovacorp.reliant.platform.iam.interfaces.rest.resources.UpdateUserPreferencesResource;

public final class UpdateUserPreferencesCommandFromResourceAssembler {
    private UpdateUserPreferencesCommandFromResourceAssembler() {
    }

    public static UpdateUserPreferencesCommand toCommandFromResource(Long userId, Long organizationId, UpdateUserPreferencesResource r) {
        return new UpdateUserPreferencesCommand(userId, organizationId, r.temperatureUnit(), r.pressureUnit(), r.flowUnit(),
                r.alertsInApp(), r.alertsByEmail(), r.minimumAlertSeverity());
    }
}
