package com.innovacorp.reliant.platform.traceability.domain.repositories;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

import java.util.List;
import java.util.Optional;

public interface FieldReturnRepository {
    FieldReturn save(FieldReturn fieldReturn);

    Optional<FieldReturn> findById(Long id);

    List<FieldReturn> findAllByComponentId(ComponentId componentId);

    List<FieldReturn> findAllBySupplierOrganizationId(OrganizationId supplierOrganizationId);

    List<FieldReturn> findAllByAssetOwnerOrganizationId(Long assetOwnerOrganizationId);
}
