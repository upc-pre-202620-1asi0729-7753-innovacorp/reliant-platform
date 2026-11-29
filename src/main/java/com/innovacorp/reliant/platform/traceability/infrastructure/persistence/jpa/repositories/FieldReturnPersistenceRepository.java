package com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.repositories;

import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.entities.FieldReturnPersistenceEntity;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldReturnPersistenceRepository extends JpaRepository<FieldReturnPersistenceEntity, Long> {

    @Query("select f from FieldReturnPersistenceEntity f where f.componentId = :componentId order by f.returnedAt desc")
    List<FieldReturnPersistenceEntity> findAllByComponentId(@Param("componentId") ComponentId componentId);

    @Query("select f from FieldReturnPersistenceEntity f where f.supplierOrganizationId = :organizationId order by f.returnedAt desc")
    List<FieldReturnPersistenceEntity> findAllBySupplierOrganizationId(@Param("organizationId") OrganizationId organizationId);

    @Query("select f from FieldReturnPersistenceEntity f where f.assetOwnerOrganizationId = :organizationId order by f.returnedAt desc")
    List<FieldReturnPersistenceEntity> findAllByAssetOwnerOrganizationId(@Param("organizationId") Long organizationId);
}
