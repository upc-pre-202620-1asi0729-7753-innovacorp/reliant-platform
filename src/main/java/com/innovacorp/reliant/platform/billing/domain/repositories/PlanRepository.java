package com.innovacorp.reliant.platform.billing.domain.repositories;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;

import java.util.List;
import java.util.Optional;

public interface PlanRepository {
    Plan save(Plan plan);

    Optional<Plan> findById(Long id);

    Optional<Plan> findByPlanType(PlanType planType);

    List<Plan> findAll();
}
