package com.innovacorp.reliant.platform.notifications.domain.model.aggregates;

import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.EmailDeliveryStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlertTest {

    private Alert critical() {
        return new Alert(new RaiseAlertCommand(1L, "CRITICAL_FAULT", "CRITICAL", "Critical fault case: oxygen_flow", "Case 7 opened", 1L, 5L, 7L, "oxygen_flow", 510.0, "fault-case:7"));
    }

    @Test
    void attendingRecordsTheUserAndCannotBeRepeated() {
        var alert = critical();

        alert.attend(9L);

        assertEquals(AlertStatus.ATTENDED, alert.getStatus());
        assertEquals(9L, alert.getAttendedByUserId());
        assertNotNull(alert.getAttendedAt());
        assertThrows(IllegalStateException.class, () -> alert.attend(9L));
    }

    @Test
    void onlyOverdueCriticalGeneratedAlertsEscalate() {
        var alert = critical();
        var raised = alert.getRaisedAt().getTime();

        assertFalse(alert.escalateIfOverdue(30 * 60_000L, raised + 10 * 60_000L));
        assertTrue(alert.escalateIfOverdue(30 * 60_000L, raised + 31 * 60_000L));
        assertEquals(AlertStatus.ESCALATED, alert.getStatus());
        assertTrue(alert.isPending());
        assertFalse(alert.escalateIfOverdue(30 * 60_000L, raised + 60 * 60_000L));
    }

    @Test
    void emailDeliveryIsRecordedWithoutChangingTheStatus() {
        var alert = critical();

        alert.recordEmailDelivery(false, 2);

        assertEquals(EmailDeliveryStatus.FAILED, alert.getEmailDeliveryStatus());
        assertEquals(AlertStatus.GENERATED, alert.getStatus());
    }
}
