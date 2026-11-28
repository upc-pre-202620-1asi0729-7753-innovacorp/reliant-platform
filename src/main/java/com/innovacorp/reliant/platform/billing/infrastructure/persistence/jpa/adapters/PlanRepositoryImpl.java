package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.billing.domain.repositories.PlanRepository;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.assemblers.PlanPersistenceAssembler;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.repositories.PlanPersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PlanRepositoryImpl implements PlanRepository {

    private final PlanPersistenceRepository persistenceRepository;

    public PlanRepositoryImpl(PlanPersistenceRepository persistenceRepository) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public Plan save(Plan plan) {
        return PlanPersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(PlanPersistenceAssembler.toPersistenceFromDomain(plan)));
    }

    @Override
    public Optional<Plan> findById(Long id) {
        return persistenceRepository.findById(id).map(PlanPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<Plan> findByPlanType(PlanType planType) {
        return persistenceRepository.findByPlanType(planType).map(PlanPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Plan> findAll() {
        return persistenceRepository.findAll().stream().map(PlanPersistenceAssembler::toDomainFromPersistence).toList();
    }
}
