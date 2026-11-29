package com.innovacorp.reliant.platform.processmonitoring.domain.model.aggregates;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.RecipeMismatchDetectedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.SpraySessionStartedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.UnassignedSessionOpenedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecipeBand;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecipeVerification;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecuperationId;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.SpraySessionStatus;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpraySessionTest {

    private final List<RecipeBand> bands = List.of(new RecipeBand("oxygen_flow", 400, 300, 340, 380, 420, 460, 500, "lpm", "flow"));
    private final Instant startedAt = Instant.parse("2026-11-29T14:00:00Z");

    private SpraySession active() {
        return new SpraySession(77L, new OrganizationId(1L), new HvofSystemId(1L), new RecuperationId(3L), 9L, 12, startedAt, null, "America/Lima",
                SpraySessionStatus.ACTIVE, null, bands, List.of());
    }

    private SpraySession unassigned() {
        return new SpraySession(78L, new OrganizationId(1L), new HvofSystemId(1L), null, 9L, 0, startedAt, null, "America/Lima",
                SpraySessionStatus.UNASSIGNED, null, List.of(), List.of());
    }

    @Test
    void unassignedSessionAcceptsReadingsAndBecomesActiveWhenAssigned() {
        var session = unassigned();
        session.onCreated();
        assertInstanceOf(UnassignedSessionOpenedEvent.class, session.domainEvents().iterator().next());
        session.clearDomainEvents();

        var reading = session.classify(1_000L, 0L, "FDR.Oxygen_Flow", "oxygen_flow", null, null, 700);
        assertTrue(reading.isMappingPending());

        session.assign(new RecuperationId(3L), 12, bands);
        assertEquals(SpraySessionStatus.ACTIVE, session.getStatus());
        assertEquals(3L, session.getRecuperationIdValue());
        assertInstanceOf(SpraySessionStartedEvent.class, session.domainEvents().iterator().next());
        assertThrows(IllegalStateException.class, () -> session.assign(new RecuperationId(3L), 12, bands));
    }

    @Test
    void controllerRecipeVerificationRaisesTheMismatchOnce() {
        var session = active();

        session.verifyControllerRecipe(12);
        assertEquals(RecipeVerification.VERIFIED, session.getRecipeVerification());

        session.verifyControllerRecipe(15);
        session.verifyControllerRecipe(15);
        assertEquals(RecipeVerification.MISMATCH, session.getRecipeVerification());
        assertEquals(1, session.domainEvents().stream().filter(RecipeMismatchDetectedEvent.class::isInstance).count());
    }

    @Test
    void sprayFlagEdgesOpenAndClosePasses() {
        var session = active();
        var start = Instant.parse("2026-11-29T15:00:00Z");

        assertTrue(session.trackSprayFlag(true, start).isEmpty());
        assertNotNull(session.getCurrentPassStartedAt());
        var pass = session.trackSprayFlag(false, start.plusSeconds(42));
        assertTrue(pass.isPresent());
        assertEquals(1, pass.get().getPassNumber());
        assertNull(session.getCurrentPassStartedAt());
        assertTrue(session.trackSprayFlag(false, start.plusSeconds(50)).isEmpty());
    }

    @Test
    void derivedReadingsAreFlaggedAsDerived() {
        var session = active();

        var derived = session.derive(1_000L, "oxygen_fuel_ratio", 2.0, "");

        assertTrue(derived.isDerived());
        assertFalse(derived.isMappingPending());
    }
}
