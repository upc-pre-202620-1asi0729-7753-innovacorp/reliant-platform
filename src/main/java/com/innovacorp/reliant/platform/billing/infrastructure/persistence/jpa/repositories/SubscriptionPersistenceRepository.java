package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.SubscriptionStatus;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.entities.SubscriptionPersistenceEntity;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPersistenceRepository extends JpaRepository<SubscriptionPersistenceEntity, Long> {

    @Query("select s from SubscriptionPersistenceEntity s where s.organizationId = :organizationId order by s.startDate desc")
    List<SubscriptionPersistenceEntity> findAllByOrganizationId(@Param("organizationId") OrganizationId organizationId);

    @Query("select s from SubscriptionPersistenceEntity s where s.organizationId = :organizationId and s.status = :status")
    List<SubscriptionPersistenceEntity> findAllByOrganizationIdAndStatus(@Param("organizationId") OrganizationId organizationId, @Param("status") SubscriptionStatus status);

    default Optional<SubscriptionPersistenceEntity> findActiveByOrganizationId(OrganizationId organizationId) {
        return findAllByOrganizationIdAndStatus(organizationId, SubscriptionStatus.ACTIVE).stream().findFirst();
    }
}
