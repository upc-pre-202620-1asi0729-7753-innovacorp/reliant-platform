package com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.entities.FieldReturnPersistenceEntity;

import java.util.ArrayList;

public final class FieldReturnPersistenceAssembler {
    private FieldReturnPersistenceAssembler() {
    }

    public static FieldReturn toDomainFromPersistence(FieldReturnPersistenceEntity e) {
        if (e == null) return null;
        return FieldReturn.reconstitute(e.getId(), e.getComponentId(), e.getCustomerId(), e.getRecuperationId(), e.getSupplierOrganizationId(),
                e.getAssetOwnerOrganizationId(), e.getRegisteredByOrganizationId(), e.getReturnedAt(), e.getHourmeterAtDelivery(), e.getHourmeterAtReturn(),
                e.getPcrTargetHours(), e.getReason(), new ArrayList<>(e.getOriginSpraySessionIds()));
    }

    public static FieldReturnPersistenceEntity toPersistenceFromDomain(FieldReturn f) {
        if (f == null) return null;
        var e = new FieldReturnPersistenceEntity();
        if (f.getId() != null) {
            e.setId(f.getId());
        }
        e.setComponentId(f.getComponentId());
        e.setCustomerId(f.getCustomerId());
        e.setRecuperationId(f.getRecuperationId());
        e.setSupplierOrganizationId(f.getSupplierOrganizationId());
        e.setAssetOwnerOrganizationId(f.getAssetOwnerOrganizationId());
        e.setRegisteredByOrganizationId(f.getRegisteredByOrganizationId());
        e.setReturnedAt(f.getReturnedAt());
        e.setHourmeterAtDelivery(f.getHourmeterAtDelivery());
        e.setHourmeterAtReturn(f.getHourmeterAtReturn());
        e.setPcrTargetHours(f.getPcrTargetHours());
        e.setPcrOutcome(f.getPcrOutcome());
        e.setReason(f.getReason());
        e.setOriginSpraySessionIds(new ArrayList<>(f.getOriginSpraySessionIds()));
        return e;
    }
}
