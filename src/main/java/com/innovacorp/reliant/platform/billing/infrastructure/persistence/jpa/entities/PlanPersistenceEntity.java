package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "plans", uniqueConstraints = @UniqueConstraint(name = "uk_plan_type", columnNames = {"plan_type"}))
@Getter
@Setter
@NoArgsConstructor
public class PlanPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_type", nullable = false, length = 20)
    private PlanType planType;

    @Column(name = "monthly_price_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyPriceAmount;

    @Column(name = "monthly_price_currency", nullable = false, length = 3)
    private String monthlyPriceCurrency;

    @Column(name = "max_monitored_systems", nullable = false)
    private int maxMonitoredSystems;

    @Column(name = "max_tracked_components", nullable = false)
    private int maxTrackedComponents;
}
