package com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.AlertSeverityThreshold;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.FlowUnit;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.PressureUnit;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.TemperatureUnit;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.converters.OrganizationIdPersistenceConverter;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_preferences", uniqueConstraints = @UniqueConstraint(name = "uk_user_preferences_user", columnNames = "user_id"))
@Getter
@Setter
@NoArgsConstructor
public class UserPreferencesPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Convert(converter = OrganizationIdPersistenceConverter.class)
    @Column(name = "organization_id", nullable = false)
    private OrganizationId organizationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "temperature_unit", nullable = false, length = 20)
    private TemperatureUnit temperatureUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "pressure_unit", nullable = false, length = 20)
    private PressureUnit pressureUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "flow_unit", nullable = false, length = 20)
    private FlowUnit flowUnit;

    @Column(name = "alerts_in_app", nullable = false)
    private boolean alertsInApp;

    @Column(name = "alerts_by_email", nullable = false)
    private boolean alertsByEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "minimum_alert_severity", nullable = false, length = 20)
    private AlertSeverityThreshold minimumAlertSeverity;
}
