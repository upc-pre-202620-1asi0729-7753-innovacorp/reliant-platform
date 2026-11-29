package com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.entities.UserPreferencesPersistenceEntity;

public final class UserPreferencesPersistenceAssembler {

    private UserPreferencesPersistenceAssembler() {
    }

    public static UserPreferences toDomainFromPersistence(UserPreferencesPersistenceEntity e) {
        if (e == null) return null;
        return UserPreferences.reconstitute(e.getId(), e.getUserId(), e.getOrganizationId(), e.getTemperatureUnit(), e.getPressureUnit(),
                e.getFlowUnit(), e.isAlertsInApp(), e.isAlertsByEmail(), e.getMinimumAlertSeverity());
    }

    public static UserPreferencesPersistenceEntity toPersistenceFromDomain(UserPreferences p) {
        if (p == null) return null;
        var e = new UserPreferencesPersistenceEntity();
        if (p.getId() != null) {
            e.setId(p.getId());
        }
        e.setUserId(p.getUserId());
        e.setOrganizationId(p.getOrganizationId());
        e.setTemperatureUnit(p.getTemperatureUnit());
        e.setPressureUnit(p.getPressureUnit());
        e.setFlowUnit(p.getFlowUnit());
        e.setAlertsInApp(p.isAlertsInApp());
        e.setAlertsByEmail(p.isAlertsByEmail());
        e.setMinimumAlertSeverity(p.getMinimumAlertSeverity());
        return e;
    }
}
