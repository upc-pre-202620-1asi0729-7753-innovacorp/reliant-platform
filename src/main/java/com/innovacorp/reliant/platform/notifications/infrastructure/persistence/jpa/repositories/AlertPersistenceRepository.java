package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertSeverity;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities.AlertPersistenceEntity;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertPersistenceRepository extends JpaRepository<AlertPersistenceEntity, Long> {

    @Query("select a from AlertPersistenceEntity a where a.organizationId = :organizationId and (:status is null or a.status = :status) order by a.raisedAt desc")
    List<AlertPersistenceEntity> findAllByOrganizationId(@Param("organizationId") OrganizationId organizationId, @Param("status") AlertStatus status);

    @Query("select count(a) from AlertPersistenceEntity a where a.organizationId = :organizationId and a.dedupeKey = :dedupeKey and a.status <> :attended")
    long countPendingByDedupeKey(@Param("organizationId") OrganizationId organizationId, @Param("dedupeKey") String dedupeKey, @Param("attended") AlertStatus attended);

    @Query("select a from AlertPersistenceEntity a where a.status = :status and a.severity = :severity")
    List<AlertPersistenceEntity> findAllByStatusAndSeverity(@Param("status") AlertStatus status, @Param("severity") AlertSeverity severity);
}
