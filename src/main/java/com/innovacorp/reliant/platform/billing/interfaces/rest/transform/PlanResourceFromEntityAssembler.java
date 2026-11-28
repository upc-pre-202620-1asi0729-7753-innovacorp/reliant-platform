package com.innovacorp.reliant.platform.billing.interfaces.rest.transform;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.PlanResource;

public class PlanResourceFromEntityAssembler {
    public static PlanResource toResourceFromEntity(Plan p) {
        return new PlanResource(p.getId(), p.getName(), p.getPlanType().name(), p.getMonthlyPriceAmount(), p.getMonthlyPriceCurrency(),
                p.getMaxMonitoredSystems(), p.getMaxTrackedComponents());
    }
}
