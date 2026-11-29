package com.innovacorp.reliant.platform.iam.domain.model.aggregates;

import com.innovacorp.reliant.platform.iam.domain.model.commands.UpdateUserPreferencesCommand;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.AlertSeverityThreshold;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.FlowUnit;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.PressureUnit;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.TemperatureUnit;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.util.Objects;

/**
 * User preferences aggregate root: the measurement units a user wants to see and how they want to be alerted.
 * One row per user; {@link #defaultsFor(Long, OrganizationId)} is what a user gets before saving anything.
 */
@Getter
public class UserPreferences extends AbstractDomainAggregateRoot<UserPreferences> {
    private Long id;
    private final Long userId;
    private final OrganizationId organizationId;
    private TemperatureUnit temperatureUnit;
    private PressureUnit pressureUnit;
    private FlowUnit flowUnit;
    private boolean alertsInApp;
    private boolean alertsByEmail;
    private AlertSeverityThreshold minimumAlertSeverity;

    public UserPreferences(Long id, Long userId, OrganizationId organizationId, TemperatureUnit temperatureUnit, PressureUnit pressureUnit,
                           FlowUnit flowUnit, boolean alertsInApp, boolean alertsByEmail, AlertSeverityThreshold minimumAlertSeverity) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("validation.user-id.positive");
        this.id = id;
        this.userId = userId;
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.temperatureUnit = Objects.requireNonNull(temperatureUnit, "temperatureUnit must not be null");
        this.pressureUnit = Objects.requireNonNull(pressureUnit, "pressureUnit must not be null");
        this.flowUnit = Objects.requireNonNull(flowUnit, "flowUnit must not be null");
        this.alertsInApp = alertsInApp;
        this.alertsByEmail = alertsByEmail;
        this.minimumAlertSeverity = Objects.requireNonNull(minimumAlertSeverity, "minimumAlertSeverity must not be null");
    }

    /** Preferences a user has until they save their own: metric units, alerts in the app only, every severity. */
    public static UserPreferences defaultsFor(Long userId, OrganizationId organizationId) {
        return new UserPreferences(null, userId, organizationId, TemperatureUnit.CELSIUS, PressureUnit.BAR, FlowUnit.LPM,
                true, false, AlertSeverityThreshold.WARNING);
    }

    public static UserPreferences reconstitute(Long id, Long userId, OrganizationId organizationId, TemperatureUnit temperatureUnit, PressureUnit pressureUnit,
                                               FlowUnit flowUnit, boolean alertsInApp, boolean alertsByEmail, AlertSeverityThreshold minimumAlertSeverity) {
        return new UserPreferences(id, userId, organizationId, temperatureUnit, pressureUnit, flowUnit, alertsInApp, alertsByEmail, minimumAlertSeverity);
    }

    public void update(UpdateUserPreferencesCommand command) {
        this.temperatureUnit = TemperatureUnit.fromString(command.temperatureUnit());
        this.pressureUnit = PressureUnit.fromString(command.pressureUnit());
        this.flowUnit = FlowUnit.fromString(command.flowUnit());
        this.alertsInApp = command.alertsInApp();
        this.alertsByEmail = command.alertsByEmail();
        this.minimumAlertSeverity = AlertSeverityThreshold.fromString(command.minimumAlertSeverity());
    }

    /** @return true when the user wants an e-mail for an alert of that severity. */
    public boolean wantsEmailFor(String severity) {
        return alertsByEmail && minimumAlertSeverity.accepts(severity);
    }

    public Long getOrganizationIdValue() {
        return organizationId.organizationId();
    }
}
