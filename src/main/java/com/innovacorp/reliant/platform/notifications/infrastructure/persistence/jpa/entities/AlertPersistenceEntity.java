package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertKind;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertSeverity;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.EmailDeliveryStatus;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.converters.OrganizationIdPersistenceConverter;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "alerts", indexes = {
        @Index(name = "ix_alert_organization", columnList = "organization_id"),
        @Index(name = "ix_alert_dedupe", columnList = "organization_id, dedupe_key, status")
})
@Getter
@Setter
@NoArgsConstructor
public class AlertPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Convert(converter = OrganizationIdPersistenceConverter.class)
    @Column(name = "organization_id", nullable = false)
    private OrganizationId organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 30)
    private AlertKind kind;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private AlertSeverity severity;

    @Column(name = "title", nullable = false, length = 160)
    private String title;

    @Column(name = "message", nullable = false, length = 600)
    private String message;

    @Column(name = "hvof_system_id")
    private Long hvofSystemId;

    @Column(name = "spray_session_id")
    private Long spraySessionId;

    @Column(name = "fault_case_id")
    private Long faultCaseId;

    @Column(name = "parameter", length = 60)
    private String parameter;

    @Column(name = "value_at_alert")
    private Double value;

    @Column(name = "dedupe_key", nullable = false, length = 120)
    private String dedupeKey;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "raised_at", nullable = false)
    private Date raisedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AlertStatus status;

    @Column(name = "attended_by_user_id")
    private Long attendedByUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "attended_at")
    private Date attendedAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "escalated_at")
    private Date escalatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "email_delivery_status", nullable = false, length = 20)
    private EmailDeliveryStatus emailDeliveryStatus;

    @Column(name = "email_recipients", nullable = false)
    private int emailRecipients;
}
