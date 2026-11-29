package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.aggregates;

import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.FaultCaseOpenedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.RecurringFaultPatternDetectedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.FaultBand;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.SpraySessionId;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FaultCaseTest {

    private final FaultRule rule = FaultRule.reconstitute(1L, new OrganizationId(1L), "oxygen_flow", FaultBand.SHUTDOWN, "Clogged oxygen line", "Check the regulator", 60);

    @Test
    void theCaseThatReachesTheThresholdRaisesTheRecurringPatternEvent() {
        var faultCase = FaultCase.open(new OrganizationId(1L), new SpraySessionId(5L), new HvofSystemId(1L), "oxygen_flow", FaultBand.SHUTDOWN, 510, 1_000L, rule)
                .markRecurring(3, 30);

        faultCase.onOpened();

        assertTrue(faultCase.isRecurring());
        assertEquals(2, faultCase.domainEvents().size());
        assertTrue(faultCase.domainEvents().stream().anyMatch(FaultCaseOpenedEvent.class::isInstance));
        assertTrue(faultCase.domainEvents().stream().anyMatch(RecurringFaultPatternDetectedEvent.class::isInstance));
    }

    @Test
    void anOrdinaryCaseOnlyRaisesTheOpenedEvent() {
        var faultCase = FaultCase.open(new OrganizationId(1L), new SpraySessionId(5L), new HvofSystemId(1L), "oxygen_flow", FaultBand.SHUTDOWN, 510, 1_000L, rule)
                .withOccurrences(1, 30);

        faultCase.onOpened();

        assertFalse(faultCase.isRecurring());
        assertEquals(1, faultCase.domainEvents().size());
    }
}
