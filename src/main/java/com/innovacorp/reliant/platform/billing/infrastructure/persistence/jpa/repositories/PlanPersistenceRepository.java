package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.entities.PlanPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanPersistenceRepository extends JpaRepository<PlanPersistenceEntity, Long> {
    Optional<PlanPersistenceEntity> findByPlanType(PlanType planType);
}
