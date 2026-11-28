package com.innovacorp.reliant.platform.billing.domain.model.aggregates;

import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Plan aggregate root: a commercial offer of Reliant (monthly price and limits) for one segment.
 * The catalog is seeded on startup; organizations subscribe to a plan of their own segment.
 */
@Getter
public class Plan extends AbstractDomainAggregateRoot<Plan> {

    private Long id;
    private final String name;
    private final PlanType planType;
    private final BigDecimal monthlyPriceAmount;
    private final String monthlyPriceCurrency;
    private final int maxMonitoredSystems;
    private final int maxTrackedComponents;

    public Plan(Long id, String name, PlanType planType, BigDecimal monthlyPriceAmount, String monthlyPriceCurrency,
                int maxMonitoredSystems, int maxTrackedComponents) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("validation.plan.name.blank");
        if (monthlyPriceAmount == null || monthlyPriceAmount.signum() < 0) throw new IllegalArgumentException("validation.plan.monthly-price.negative");
        if (monthlyPriceCurrency == null || !monthlyPriceCurrency.matches("^[A-Z]{3}$")) throw new IllegalArgumentException("validation.plan.currency.format");
        if (maxMonitoredSystems < 0 || maxTrackedComponents < 0) throw new IllegalArgumentException("validation.plan.limits.negative");
        this.id = id;
        this.name = name.trim();
        this.planType = Objects.requireNonNull(planType, "planType must not be null");
        this.monthlyPriceAmount = monthlyPriceAmount;
        this.monthlyPriceCurrency = monthlyPriceCurrency;
        this.maxMonitoredSystems = maxMonitoredSystems;
        this.maxTrackedComponents = maxTrackedComponents;
    }

    public static Plan reconstitute(Long id, String name, PlanType planType, BigDecimal monthlyPriceAmount, String monthlyPriceCurrency,
                                    int maxMonitoredSystems, int maxTrackedComponents) {
        return new Plan(id, name, planType, monthlyPriceAmount, monthlyPriceCurrency, maxMonitoredSystems, maxTrackedComponents);
    }

    public boolean serves(PlanType planType) {
        return this.planType == planType;
    }
}
