package com.innovacorp.reliant.platform.notifications.domain.model.aggregates;

import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.events.AlertRaisedEvent;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertKind;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertSeverity;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.EmailDeliveryStatus;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.util.Date;
import java.util.Objects;

/**
 * Alert aggregate root: something the organization's people must know now (US31, US32, US43, US56, US57), addressed to
 * the organization and visible in the platform; e-mailed when a user asked for that channel (US51).
 * Lifecycle: GENERATED → ATTENDED (US34) | ESCALATED (critical and overdue).
 */
@Getter
public class Alert extends AbstractDomainAggregateRoot<Alert> {
    private Long id;
    private final OrganizationId organizationId;
    private final AlertKind kind;
    private final AlertSeverity severity;
    private final String title;
    private final String message;
    private final Long hvofSystemId;
    private final Long spraySessionId;
    private final Long faultCaseId;
    private final String parameter;
    private final Double value;
    private final String dedupeKey;
    private final Date raisedAt;
    private AlertStatus status;
    private Long attendedByUserId;
    private Date attendedAt;
    private Date escalatedAt;
    private EmailDeliveryStatus emailDeliveryStatus;
    private int emailRecipients;

    public Alert(Long id, OrganizationId organizationId, AlertKind kind, AlertSeverity severity, String title, String message, Long hvofSystemId,
                 Long spraySessionId, Long faultCaseId, String parameter, Double value, String dedupeKey, Date raisedAt, AlertStatus status,
                 Long attendedByUserId, Date attendedAt, Date escalatedAt, EmailDeliveryStatus emailDeliveryStatus, int emailRecipients) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("validation.alert.title.blank");
        this.id = id;
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.kind = Objects.requireNonNull(kind, "kind must not be null");
        this.severity = Objects.requireNonNull(severity, "severity must not be null");
        this.title = title.trim();
        this.message = message == null ? "" : message.trim();
        this.hvofSystemId = hvofSystemId;
        this.spraySessionId = spraySessionId;
        this.faultCaseId = faultCaseId;
        this.parameter = parameter;
        this.value = value;
        this.dedupeKey = dedupeKey == null ? "" : dedupeKey;
        this.raisedAt = raisedAt == null ? new Date() : raisedAt;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.attendedByUserId = attendedByUserId;
        this.attendedAt = attendedAt;
        this.escalatedAt = escalatedAt;
        this.emailDeliveryStatus = emailDeliveryStatus == null ? EmailDeliveryStatus.NOT_REQUESTED : emailDeliveryStatus;
        this.emailRecipients = emailRecipients;
    }

    public Alert(RaiseAlertCommand c) {
        this(null, new OrganizationId(c.organizationId()), AlertKind.valueOf(c.kind()), AlertSeverity.fromString(c.severity()), c.title(), c.message(),
                c.hvofSystemId(), c.spraySessionId(), c.faultCaseId(), c.parameter(), c.value(), c.dedupeKey(), new Date(), AlertStatus.GENERATED,
                null, null, null, EmailDeliveryStatus.NOT_REQUESTED, 0);
    }

    public static Alert reconstitute(Long id, OrganizationId organizationId, AlertKind kind, AlertSeverity severity, String title, String message, Long hvofSystemId,
                                     Long spraySessionId, Long faultCaseId, String parameter, Double value, String dedupeKey, Date raisedAt, AlertStatus status,
                                     Long attendedByUserId, Date attendedAt, Date escalatedAt, EmailDeliveryStatus emailDeliveryStatus, Integer emailRecipients) {
        return new Alert(id, organizationId, kind, severity, title, message, hvofSystemId, spraySessionId, faultCaseId, parameter, value, dedupeKey, raisedAt, status,
                attendedByUserId, attendedAt, escalatedAt, emailDeliveryStatus, emailRecipients == null ? 0 : emailRecipients);
    }

    /** US34: records who attended the alert and when. ESCALATED alerts can still be attended. */
    public void attend(Long userId) {
        if (status == AlertStatus.ATTENDED) throw new IllegalStateException("The alert was already attended");
        this.attendedByUserId = Objects.requireNonNull(userId, "userId must not be null");
        this.attendedAt = new Date();
        this.status = AlertStatus.ATTENDED;
    }

    /** US34 scenario 2: a CRITICAL alert nobody attended in time is escalated to the administrators. */
    public boolean escalateIfOverdue(long olderThanMillis, long nowMillis) {
        if (status != AlertStatus.GENERATED || severity != AlertSeverity.CRITICAL) return false;
        if (nowMillis - raisedAt.getTime() < olderThanMillis) return false;
        this.status = AlertStatus.ESCALATED;
        this.escalatedAt = new Date(nowMillis);
        return true;
    }

    public void recordEmailDelivery(boolean sent, int recipients) {
        this.emailDeliveryStatus = sent ? EmailDeliveryStatus.SENT : EmailDeliveryStatus.FAILED;
        this.emailRecipients = recipients;
    }

    public boolean isPending() {
        return status != AlertStatus.ATTENDED;
    }

    public boolean isOwnedBy(Long organizationId) {
        return this.organizationId.organizationId().equals(organizationId);
    }

    public Long getOrganizationIdValue() {
        return organizationId.organizationId();
    }

    /** Called by the repository adapter once the id is known. Never on reconstitution. */
    public void onRaised() {
        registerDomainEvent(new AlertRaisedEvent(id, getOrganizationIdValue(), kind.name(), severity.name()));
    }
}
