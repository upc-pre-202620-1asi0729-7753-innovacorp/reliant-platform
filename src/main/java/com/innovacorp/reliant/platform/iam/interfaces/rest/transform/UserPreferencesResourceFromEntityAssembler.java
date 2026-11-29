package com.innovacorp.reliant.platform.iam.interfaces.rest.transform;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.interfaces.rest.resources.UserPreferencesResource;

public final class UserPreferencesResourceFromEntityAssembler {
    private UserPreferencesResourceFromEntityAssembler() {
    }

    public static UserPreferencesResource toResourceFromEntity(UserPreferences p) {
        return new UserPreferencesResource(p.getUserId(), p.getTemperatureUnit().name(), p.getPressureUnit().name(), p.getFlowUnit().name(),
                p.isAlertsInApp(), p.isAlertsByEmail(), p.getMinimumAlertSeverity().name(), p.getId() != null);
    }
}
