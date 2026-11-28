package com.innovacorp.reliant.platform.billing.application.internal.commandservices;

import com.innovacorp.reliant.platform.billing.application.commandservices.PlanCommandService;
import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.domain.model.commands.SeedPlansCommand;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.billing.domain.repositories.PlanRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Plan Command Service Implementation. The catalog mirrors the landing page: Operator (recuperation suppliers,
 * S/ 70 per month, one monitored HVOF system) and Asset Owner (mining companies, S/ 100 per month, 200 tracked components).
 */
@Service
public class PlanCommandServiceImpl implements PlanCommandService {
    private final PlanRepository planRepository;

    public PlanCommandServiceImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public void handle(SeedPlansCommand command) {
        if (planRepository.findByPlanType(PlanType.OPERATOR).isEmpty()) {
            planRepository.save(new Plan(null, "Operator", PlanType.OPERATOR, new BigDecimal("70.00"), "PEN", 1, 0));
        }
        if (planRepository.findByPlanType(PlanType.ASSET_OWNER).isEmpty()) {
            planRepository.save(new Plan(null, "Asset Owner", PlanType.ASSET_OWNER, new BigDecimal("100.00"), "PEN", 0, 200));
        }
    }
}
