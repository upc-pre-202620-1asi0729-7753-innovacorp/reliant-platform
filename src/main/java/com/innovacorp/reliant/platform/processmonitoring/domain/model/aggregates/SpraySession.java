package com.innovacorp.reliant.platform.processmonitoring.domain.model.aggregates;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.entities.ProcessReading;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.entities.SprayPass;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.OutOfBandReadingDetectedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.RecipeMismatchDetectedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.SpraySessionCompletedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.SpraySessionStartedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.events.UnassignedSessionOpenedEvent;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.*;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Spray session aggregate root. Holds a frozen copy of the recipe bands and classifies incoming readings.
 *
 * <p>A session is normally started by an operator for a recuperation (ACTIVE). Telemetry that arrives while no session
 * is active opens an UNASSIGNED session that keeps the readings until an operator assigns a recuperation and recipe
 * (US57). Controller tags with a role are interpreted instead of classified: RECIPE_NUMBER verifies the recipe
 * (US56) and SPRAY_ACTIVE opens and closes passes automatically (US57).</p>
 */
@Getter
public class SpraySession extends AbstractDomainAggregateRoot<SpraySession> {
    private Long id;
    private final OrganizationId organizationId;
    private final HvofSystemId hvofSystemId;
    private RecuperationId recuperationId;
    private final Long operatorId;
    private Integer recipeNumber;
    private final Instant startedAt;
    private Instant endedAt;
    private final String timeZone;
    private SpraySessionStatus status;
    private String abortReason;
    private final List<RecipeBand> recipeBands;
    private final List<SprayPass> passes;
    private RecipeVerification recipeVerification;
    private boolean recipeApplicabilityWarning;
    private Instant currentPassStartedAt;

    public SpraySession(Long id, OrganizationId organizationId, HvofSystemId hvofSystemId, RecuperationId recuperationId, Long operatorId, Integer recipeNumber,
                        Instant startedAt, Instant endedAt, String timeZone, SpraySessionStatus status, String abortReason,
                        List<RecipeBand> recipeBands, List<SprayPass> passes) {
        this.status = Objects.requireNonNull(status, "status must not be null");
        boolean unassigned = status == SpraySessionStatus.UNASSIGNED;
        if (operatorId == null || operatorId <= 0) throw new IllegalArgumentException("validation.spray-session.operator-id.positive");
        if (!unassigned && (recipeNumber == null || recipeNumber <= 0)) throw new IllegalArgumentException("validation.recipe-number.positive");
        if (!unassigned && (recipeBands == null || recipeBands.isEmpty())) throw new IllegalArgumentException("validation.spray-session.recipe-bands.empty");
        if (!unassigned && recuperationId == null) throw new IllegalArgumentException("validation.recuperation-id.positive");
        this.id = id;
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.hvofSystemId = Objects.requireNonNull(hvofSystemId, "hvofSystemId must not be null");
        this.recuperationId = recuperationId;
        this.operatorId = operatorId;
        this.recipeNumber = recipeNumber == null ? 0 : recipeNumber;
        this.startedAt = startedAt == null ? Instant.now() : startedAt;
        this.endedAt = endedAt;
        this.timeZone = timeZone == null || timeZone.isBlank() ? "America/Lima" : timeZone.trim();
        this.abortReason = abortReason;
        this.recipeBands = new ArrayList<>(recipeBands == null ? List.of() : recipeBands);
        this.passes = new ArrayList<>(passes == null ? List.of() : passes);
        this.recipeVerification = RecipeVerification.PENDING;
        this.recipeApplicabilityWarning = false;
        this.currentPassStartedAt = null;
    }

    public SpraySession(OrganizationId organizationId, HvofSystemId hvofSystemId, RecuperationId recuperationId, Long operatorId, Integer recipeNumber,
                        String timeZone, List<RecipeBand> recipeBands) {
        this(null, organizationId, hvofSystemId, recuperationId, operatorId, recipeNumber, Instant.now(), null, timeZone, SpraySessionStatus.ACTIVE, null, recipeBands, List.of());
    }

    /** Session opened by telemetry that found no active session on the system (US57). */
    public static SpraySession unassigned(OrganizationId organizationId, HvofSystemId hvofSystemId, Long operatorId, String timeZone) {
        return new SpraySession(null, organizationId, hvofSystemId, null, operatorId, 0, Instant.now(), null, timeZone, SpraySessionStatus.UNASSIGNED, null, List.of(), List.of());
    }

    public static SpraySession reconstitute(Long id, OrganizationId organizationId, HvofSystemId hvofSystemId, RecuperationId recuperationId, Long operatorId,
                                            Integer recipeNumber, Instant startedAt, Instant endedAt, String timeZone, SpraySessionStatus status, String abortReason,
                                            List<RecipeBand> recipeBands, List<SprayPass> passes) {
        return new SpraySession(id, organizationId, hvofSystemId, recuperationId, operatorId, recipeNumber, startedAt, endedAt, timeZone, status, abortReason, recipeBands, passes);
    }

    public static SpraySession reconstitute(Long id, OrganizationId organizationId, HvofSystemId hvofSystemId, RecuperationId recuperationId, Long operatorId,
                                            Integer recipeNumber, Instant startedAt, Instant endedAt, String timeZone, SpraySessionStatus status, String abortReason,
                                            List<RecipeBand> recipeBands, List<SprayPass> passes, RecipeVerification recipeVerification,
                                            Boolean recipeApplicabilityWarning, Instant currentPassStartedAt) {
        var session = reconstitute(id, organizationId, hvofSystemId, recuperationId, operatorId, recipeNumber, startedAt, endedAt, timeZone, status, abortReason, recipeBands, passes);
        session.recipeVerification = recipeVerification == null ? RecipeVerification.PENDING : recipeVerification;
        session.recipeApplicabilityWarning = Boolean.TRUE.equals(recipeApplicabilityWarning);
        session.currentPassStartedAt = currentPassStartedAt;
        return session;
    }

    public boolean isActive() { return status == SpraySessionStatus.ACTIVE; }

    public boolean isUnassigned() { return status == SpraySessionStatus.UNASSIGNED; }

    /** ACTIVE and UNASSIGNED sessions accept telemetry. */
    public boolean acceptsReadings() { return isActive() || isUnassigned(); }

    public Optional<RecipeBand> bandFor(String parameter) {
        return recipeBands.stream().filter(b -> b.parameter().equals(parameter)).findFirst();
    }

    /** Classifies a raw reading against the frozen bands; registers an event when it deviates. */
    public ProcessReading classify(long epochMillis, long plcClockOffsetMillis, String tagPath, String parameter, Long subsystemId, Long partId, double value) {
        if (!acceptsReadings()) throw new IllegalStateException("Readings can only be ingested into an active or unassigned session");
        var band = bandFor(parameter);
        var classified = band.map(b -> b.classify(value)).orElse(Band.NOMINAL);
        var reading = new ProcessReading(id, epochMillis, plcClockOffsetMillis, tagPath, parameter, subsystemId, partId, value,
                band.map(RecipeBand::unitSymbol).orElse(""), band.map(RecipeBand::unitCategory).orElse(""), classified, false, band.isEmpty());
        if (classified.isDeviation()) {
            registerDomainEvent(OutOfBandReadingDetectedEvent.from(reading, getHvofSystemIdValue(), getOrganizationIdValue()));
        }
        return reading;
    }

    /** A reading the platform computed from two measured parameters of the recipe (US55). Stored as derived, never pending. */
    public ProcessReading derive(long epochMillis, String name, double value, String unitSymbol) {
        if (!acceptsReadings()) throw new IllegalStateException("Readings can only be ingested into an active or unassigned session");
        var band = bandFor(name);
        var classified = band.map(b -> b.classify(value)).orElse(Band.NOMINAL);
        var reading = new ProcessReading(id, epochMillis, 0L, "derived:" + name, name, null, null, value,
                band.map(RecipeBand::unitSymbol).orElse(unitSymbol == null ? "" : unitSymbol), band.map(RecipeBand::unitCategory).orElse("derived"), classified, true, false);
        if (classified.isDeviation()) {
            registerDomainEvent(OutOfBandReadingDetectedEvent.from(reading, getHvofSystemIdValue(), getOrganizationIdValue()));
        }
        return reading;
    }

    /**
     * Interprets the RECIPE_NUMBER tag (US56): the first match marks the recipe VERIFIED; a different number marks it
     * MISMATCH and raises the event once. UNASSIGNED sessions have no recipe to verify yet.
     */
    public void verifyControllerRecipe(int receivedRecipeNumber) {
        if (!isActive()) return;
        if (receivedRecipeNumber == recipeNumber) {
            if (recipeVerification != RecipeVerification.MISMATCH) recipeVerification = RecipeVerification.VERIFIED;
            return;
        }
        if (recipeVerification != RecipeVerification.MISMATCH) {
            recipeVerification = RecipeVerification.MISMATCH;
            registerDomainEvent(new RecipeMismatchDetectedEvent(id, getOrganizationIdValue(), getHvofSystemIdValue(), recipeNumber, receivedRecipeNumber,
                    "CONTROLLER_RECIPE_DIFFERS"));
        }
    }

    /** Flags, at start, that the recipe does not apply to the component type of the recuperation (US56). Raised once. */
    public void flagRecipeNotApplicable() {
        if (recipeApplicabilityWarning) return;
        recipeApplicabilityWarning = true;
        registerDomainEvent(new RecipeMismatchDetectedEvent(id, getOrganizationIdValue(), getHvofSystemIdValue(), recipeNumber, recipeNumber,
                "RECIPE_NOT_APPLICABLE_TO_COMPONENT"));
    }

    /** Interprets the SPRAY_ACTIVE tag (US57): rising edge opens a pass, falling edge closes it with the next pass number. */
    public Optional<SprayPass> trackSprayFlag(boolean sprayActive, Instant at) {
        if (!acceptsReadings()) throw new IllegalStateException("Passes can only be tracked in an active or unassigned session");
        if (sprayActive) {
            if (currentPassStartedAt == null) currentPassStartedAt = at;
            return Optional.empty();
        }
        if (currentPassStartedAt == null) return Optional.empty();
        var started = currentPassStartedAt;
        currentPassStartedAt = null;
        var nextNumber = passes.stream().mapToInt(SprayPass::getPassNumber).max().orElse(0) + 1;
        var pass = new SprayPass(nextNumber, started, at.isBefore(started) ? started : at);
        passes.add(pass);
        return Optional.of(pass);
    }

    public SprayPass registerPass(int passNumber, Instant startedAt, Instant endedAt) {
        if (!isActive()) throw new IllegalStateException("Passes can only be registered in an active session");
        if (passes.stream().anyMatch(p -> p.getPassNumber() == passNumber)) {
            throw new IllegalStateException("Pass number " + passNumber + " already exists in this session");
        }
        var pass = new SprayPass(passNumber, startedAt, endedAt);
        passes.add(pass);
        return pass;
    }

    /** UNASSIGNED → ACTIVE: the operator says which recuperation and recipe the telemetry belongs to (US57). */
    public void assign(RecuperationId recuperationId, Integer recipeNumber, List<RecipeBand> bands) {
        if (!isUnassigned()) throw new IllegalStateException("Only unassigned sessions can be assigned to a recuperation");
        if (recipeNumber == null || recipeNumber <= 0) throw new IllegalArgumentException("validation.recipe-number.positive");
        if (bands == null || bands.isEmpty()) throw new IllegalArgumentException("validation.spray-session.recipe-bands.empty");
        this.recuperationId = Objects.requireNonNull(recuperationId, "recuperationId must not be null");
        this.recipeNumber = recipeNumber;
        this.recipeBands.clear();
        this.recipeBands.addAll(bands);
        this.status = SpraySessionStatus.ACTIVE;
        registerDomainEvent(SpraySessionStartedEvent.from(this));
    }

    public void complete() {
        if (!isActive()) throw new IllegalStateException("Only active sessions can be completed");
        status = SpraySessionStatus.COMPLETED;
        endedAt = Instant.now();
        registerDomainEvent(SpraySessionCompletedEvent.from(this));
    }

    public void abort(String reason) {
        if (!acceptsReadings()) throw new IllegalStateException("Only active or unassigned sessions can be aborted");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("validation.spray-session.abort-reason.blank");
        status = SpraySessionStatus.ABORTED;
        abortReason = reason.trim();
        endedAt = Instant.now();
        registerDomainEvent(SpraySessionCompletedEvent.from(this));
    }

    public Long getOrganizationIdValue() { return organizationId.organizationId(); }
    public Long getHvofSystemIdValue() { return hvofSystemId.hvofSystemId(); }
    public Long getRecuperationIdValue() { return recuperationId == null ? null : recuperationId.recuperationId(); }

    /** Called by the repository adapter once the id is known. Never on reconstitution. */
    public void onCreated() {
        if (isUnassigned()) {
            registerDomainEvent(new UnassignedSessionOpenedEvent(id, getOrganizationIdValue(), getHvofSystemIdValue()));
        } else {
            registerDomainEvent(SpraySessionStartedEvent.from(this));
        }
    }
}
