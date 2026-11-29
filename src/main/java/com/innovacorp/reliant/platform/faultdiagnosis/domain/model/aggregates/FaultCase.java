package com.innovacorp.reliant.platform.faultdiagnosis.domain.model.aggregates;

import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.FaultCaseOpenedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.events.RecurringFaultPatternDetectedEvent;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.*;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.util.Date;
import java.util.Objects;

/**
 * A deviation that matched a FaultRule. Lifecycle: OPEN -> ACKNOWLEDGED -> RESOLVED.
 */
@Getter
public class FaultCase extends AbstractDomainAggregateRoot<FaultCase> {

    private Long id;
    private final OrganizationId organizationId;
    private final SpraySessionId spraySessionId;
    private final HvofSystemId hvofSystemId;
    private final String parameter;
    private final FaultBand band;
    private final double value;
    private final long epochMillis;
    private final String probableCause;
    private final String recommendedAction;
    private FaultCaseStatus status;
    private UserId acknowledgedBy;
    private Date acknowledgedAt;
    private UserId resolvedBy;
    private Date resolvedAt;
    private String resolutionNotes;
    /** Recurrence data computed when the case is opened (US29). */
    private boolean recurring;
    private int occurrencesInPeriod;
    private int recurrencePeriodDays;

    private FaultCase(Long id, OrganizationId organizationId, SpraySessionId spraySessionId, HvofSystemId hvofSystemId, String parameter, FaultBand band,
                      double value, long epochMillis, String probableCause, String recommendedAction, FaultCaseStatus status,
                      UserId acknowledgedBy, Date acknowledgedAt, UserId resolvedBy, Date resolvedAt, String resolutionNotes) {
        this.id = id;
        this.organizationId = Objects.requireNonNull(organizationId);
        this.spraySessionId = Objects.requireNonNull(spraySessionId);
        this.hvofSystemId = Objects.requireNonNull(hvofSystemId);
        this.parameter = Objects.requireNonNull(parameter);
        this.band = Objects.requireNonNull(band);
        this.value = value;
        this.epochMillis = epochMillis;
        this.probableCause = Objects.requireNonNull(probableCause);
        this.recommendedAction = Objects.requireNonNull(recommendedAction);
        this.status = Objects.requireNonNull(status);
        this.acknowledgedBy = acknowledgedBy;
        this.acknowledgedAt = acknowledgedAt;
        this.resolvedBy = resolvedBy;
        this.resolvedAt = resolvedAt;
        this.resolutionNotes = resolutionNotes;
    }

    /** Opens a case from a deviation and the rule that matched it. */
    public static FaultCase open(OrganizationId organizationId, SpraySessionId spraySessionId, HvofSystemId hvofSystemId, String parameter, FaultBand band,
                                 double value, long epochMillis, FaultRule rule) {
        return new FaultCase(null, organizationId, spraySessionId, hvofSystemId, parameter, band, value, epochMillis,
                rule.getProbableCause(), rule.getRecommendedAction(), FaultCaseStatus.OPEN, null, null, null, null, null);
    }

    /**
     * Marks the case as the one that reached the recurrence threshold (US29): {@code occurrences} cases of the same
     * HVOF system, parameter and band within {@code periodDays}, this one included. Called before the first save.
     */
    public FaultCase markRecurring(int occurrences, int periodDays) {
        this.recurring = true;
        this.occurrencesInPeriod = occurrences;
        this.recurrencePeriodDays = periodDays;
        return this;
    }

    public FaultCase withOccurrences(int occurrences, int periodDays) {
        this.occurrencesInPeriod = occurrences;
        this.recurrencePeriodDays = periodDays;
        return this;
    }

    public static FaultCase reconstitute(Long id, OrganizationId organizationId, SpraySessionId spraySessionId, HvofSystemId hvofSystemId, String parameter, FaultBand band,
                                         double value, long epochMillis, String probableCause, String recommendedAction, FaultCaseStatus status,
                                         UserId acknowledgedBy, Date acknowledgedAt, UserId resolvedBy, Date resolvedAt, String resolutionNotes) {
        return new FaultCase(id, organizationId, spraySessionId, hvofSystemId, parameter, band, value, epochMillis, probableCause, recommendedAction, status,
                acknowledgedBy, acknowledgedAt, resolvedBy, resolvedAt, resolutionNotes);
    }

    public static FaultCase reconstitute(Long id, OrganizationId organizationId, SpraySessionId spraySessionId, HvofSystemId hvofSystemId, String parameter, FaultBand band,
                                         double value, long epochMillis, String probableCause, String recommendedAction, FaultCaseStatus status,
                                         UserId acknowledgedBy, Date acknowledgedAt, UserId resolvedBy, Date resolvedAt, String resolutionNotes,
                                         Boolean recurring, Integer occurrencesInPeriod, Integer recurrencePeriodDays) {
        var faultCase = reconstitute(id, organizationId, spraySessionId, hvofSystemId, parameter, band, value, epochMillis, probableCause, recommendedAction, status,
                acknowledgedBy, acknowledgedAt, resolvedBy, resolvedAt, resolutionNotes);
        faultCase.recurring = Boolean.TRUE.equals(recurring);
        faultCase.occurrencesInPeriod = occurrencesInPeriod == null ? 0 : occurrencesInPeriod;
        faultCase.recurrencePeriodDays = recurrencePeriodDays == null ? 0 : recurrencePeriodDays;
        return faultCase;
    }

    public void onOpened() {
        registerDomainEvent(new FaultCaseOpenedEvent(id, organizationId.organizationId(), spraySessionId.spraySessionId(), hvofSystemId.hvofSystemId(), parameter,
                band.name(), value, epochMillis, probableCause, recommendedAction, recurring, occurrencesInPeriod));
        if (recurring) {
            registerDomainEvent(new RecurringFaultPatternDetectedEvent(id, organizationId.organizationId(), hvofSystemId.hvofSystemId(), parameter, band.name(),
                    occurrencesInPeriod, recurrencePeriodDays));
        }
    }

    public void acknowledge(UserId userId) {
        if (status != FaultCaseStatus.OPEN) throw new IllegalStateException("Only OPEN cases can be acknowledged (current: " + status + ")");
        this.acknowledgedBy = Objects.requireNonNull(userId);
        this.acknowledgedAt = new Date();
        this.status = FaultCaseStatus.ACKNOWLEDGED;
    }

    public void resolve(UserId userId, String notes) {
        if (status == FaultCaseStatus.RESOLVED) throw new IllegalStateException("Case is already RESOLVED");
        if (status == FaultCaseStatus.OPEN) acknowledge(userId);
        this.resolvedBy = Objects.requireNonNull(userId);
        this.resolvedAt = new Date();
        this.resolutionNotes = notes == null ? null : notes.trim();
        this.status = FaultCaseStatus.RESOLVED;
    }

    public boolean isOwnedBy(Long organizationId) {
        return this.organizationId.organizationId().equals(organizationId);
    }

    public Long getOrganizationIdValue() {
        return organizationId.organizationId();
    }

    public Long getSpraySessionIdValue() {
        return spraySessionId.spraySessionId();
    }

    public Long getHvofSystemIdValue() {
        return hvofSystemId.hvofSystemId();
    }

    public Long getAcknowledgedByValue() {
        return acknowledgedBy == null ? null : acknowledgedBy.userId();
    }

    public Long getResolvedByValue() {
        return resolvedBy == null ? null : resolvedBy.userId();
    }
}