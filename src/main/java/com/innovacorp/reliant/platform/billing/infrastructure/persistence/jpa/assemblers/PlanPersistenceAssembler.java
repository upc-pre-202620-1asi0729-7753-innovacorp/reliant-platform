package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.entities.PlanPersistenceEntity;

public final class PlanPersistenceAssembler {

    private PlanPersistenceAssembler() {
    }

    public static Plan toDomainFromPersistence(PlanPersistenceEntity e) {
        if (e == null) return null;
        return Plan.reconstitute(e.getId(), e.getName(), e.getPlanType(), e.getMonthlyPriceAmount(), e.getMonthlyPriceCurrency(),
                e.getMaxMonitoredSystems(), e.getMaxTrackedComponents());
    }

    public static PlanPersistenceEntity toPersistenceFromDomain(Plan p) {
        if (p == null) return null;
        var e = new PlanPersistenceEntity();
        if (p.getId() != null) {
            e.setId(p.getId());
        }
        e.setName(p.getName());
        e.setPlanType(p.getPlanType());
        e.setMonthlyPriceAmount(p.getMonthlyPriceAmount());
        e.setMonthlyPriceCurrency(p.getMonthlyPriceCurrency());
        e.setMaxMonitoredSystems(p.getMaxMonitoredSystems());
        e.setMaxTrackedComponents(p.getMaxTrackedComponents());
        return e;
    }
}
