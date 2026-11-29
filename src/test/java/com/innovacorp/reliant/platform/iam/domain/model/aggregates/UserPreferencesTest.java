package com.innovacorp.reliant.platform.iam.domain.model.aggregates;

import com.innovacorp.reliant.platform.iam.domain.model.commands.UpdateUserPreferencesCommand;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.AlertSeverityThreshold;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.TemperatureUnit;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserPreferencesTest {

    @Test
    void defaultsAreMetricInAppOnlyAndEverySeverity() {
        var preferences = UserPreferences.defaultsFor(7L, new OrganizationId(1L));

        assertEquals(TemperatureUnit.CELSIUS, preferences.getTemperatureUnit());
        assertTrue(preferences.isAlertsInApp());
        assertFalse(preferences.isAlertsByEmail());
        assertFalse(preferences.wantsEmailFor("CRITICAL"));
    }

    @Test
    void emailIsWantedOnlyAboveTheChosenSeverity() {
        var preferences = UserPreferences.defaultsFor(7L, new OrganizationId(1L));
        preferences.update(new UpdateUserPreferencesCommand(7L, 1L, "FAHRENHEIT", "PSI", "SCFH", true, true, "CRITICAL"));

        assertEquals(AlertSeverityThreshold.CRITICAL, preferences.getMinimumAlertSeverity());
        assertTrue(preferences.wantsEmailFor("CRITICAL"));
        assertFalse(preferences.wantsEmailFor("WARNING"));
    }

    @Test
    void invalidUnitsThrowBundleKeys() {
        var preferences = UserPreferences.defaultsFor(7L, new OrganizationId(1L));
        var exception = assertThrows(IllegalArgumentException.class,
                () -> preferences.update(new UpdateUserPreferencesCommand(7L, 1L, "KELVIN", "BAR", "LPM", true, false, "WARNING")));

        assertEquals("validation.temperature-unit.invalid", exception.getMessage());
    }
}
