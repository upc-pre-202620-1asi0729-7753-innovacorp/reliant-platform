package com.innovacorp.reliant.platform.traceability.interfaces.rest.transform;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.FieldReturnResource;

public final class FieldReturnResourceFromEntityAssembler {
    private FieldReturnResourceFromEntityAssembler() {
    }

    public static FieldReturnResource toResourceFromEntity(FieldReturn f) {
        return new FieldReturnResource(f.getId(), f.getComponentIdValue(), f.getCustomerIdValue(), f.getRecuperationId(), f.getSupplierOrganizationIdValue(),
                f.getAssetOwnerOrganizationId(), f.getReturnedAt(), f.getHourmeterAtDelivery(), f.getHourmeterAtReturn(), f.getServiceLifeHours(),
                f.getPcrTargetHours(), f.getPcrOutcome().name(), f.getReason(), f.getOriginSpraySessionIds());
    }
}
