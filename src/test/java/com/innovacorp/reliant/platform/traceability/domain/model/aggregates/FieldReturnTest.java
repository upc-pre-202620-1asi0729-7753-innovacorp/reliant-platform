package com.innovacorp.reliant.platform.traceability.domain.model.aggregates;

import com.innovacorp.reliant.platform.traceability.domain.model.events.PrematureFailureDetectedEvent;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrOutcome;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FieldReturnTest {

    private FieldReturn returned(int hourmeterAtReturn, Integer pcrTarget) {
        return new FieldReturn(null, new ComponentId(4L), new CustomerId(2L), 7L, new OrganizationId(1L), 9L, new OrganizationId(9L),
                LocalDate.of(2026, 11, 20), 12_000, hourmeterAtReturn, pcrTarget, "Wear on the chrome layer", List.of(31L, 32L));
    }

    @Test
    void serviceLifeIsComparedWithThePcrTarget() {
        assertEquals(PcrOutcome.ACHIEVED, returned(16_500, 4_000).getPcrOutcome());
        assertEquals(4_500, returned(16_500, 4_000).getServiceLifeHours());
        assertEquals(PcrOutcome.PREMATURE_FAILURE, returned(13_800, 4_000).getPcrOutcome());
        assertEquals(PcrOutcome.NOT_EVALUABLE, returned(13_800, null).getPcrOutcome());
    }

    @Test
    void prematureFailureRaisesTheEventWithTheOriginSessions() {
        var fieldReturn = FieldReturn.reconstitute(55L, new ComponentId(4L), new CustomerId(2L), 7L, new OrganizationId(1L), 9L, new OrganizationId(9L),
                LocalDate.of(2026, 11, 20), 12_000, 13_800, 4_000, "Premature wear", List.of(31L, 32L));

        fieldReturn.onRegistered();

        var event = assertInstanceOf(PrematureFailureDetectedEvent.class, fieldReturn.domainEvents().iterator().next());
        assertEquals(List.of(31L, 32L), event.originSpraySessionIds());
        assertEquals(1L, event.supplierOrganizationId());
    }

    @Test
    void hourmeterCannotGoBackwards() {
        var exception = assertThrows(IllegalArgumentException.class, () -> returned(11_000, 4_000));
        assertEquals("validation.field-return.hourmeter.before-delivery", exception.getMessage());
    }
}
