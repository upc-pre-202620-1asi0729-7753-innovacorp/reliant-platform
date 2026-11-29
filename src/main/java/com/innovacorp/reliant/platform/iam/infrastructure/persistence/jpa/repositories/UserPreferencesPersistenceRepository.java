package com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.entities.UserPreferencesPersistenceEntity;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPreferencesPersistenceRepository extends JpaRepository<UserPreferencesPersistenceEntity, Long> {

    @Query("select p from UserPreferencesPersistenceEntity p where p.userId = :userId")
    Optional<UserPreferencesPersistenceEntity> findByUserId(@Param("userId") Long userId);

    @Query("select p from UserPreferencesPersistenceEntity p where p.organizationId = :organizationId")
    List<UserPreferencesPersistenceEntity> findAllByOrganizationId(@Param("organizationId") OrganizationId organizationId);
}
