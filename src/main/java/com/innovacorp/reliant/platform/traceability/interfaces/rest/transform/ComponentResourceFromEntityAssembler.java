package com.innovacorp.reliant.platform.traceability.interfaces.rest.transform;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.RecoveredComponent;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.ComponentResource;

import java.time.LocalDate;

public class ComponentResourceFromEntityAssembler {
    public static ComponentResource toResourceFromEntity(RecoveredComponent entity) {
        return toResourceFromEntity(entity, null, null, null);
    }

    public static ComponentResource toResourceFromEntity(RecoveredComponent entity, Long supplierOrganizationId, String supplierLegalName, LocalDate lastDeliveredAt) {
        return new ComponentResource(entity.getId(), entity.getSerialNumber(), entity.getPartNumber(), entity.getComponentType().name(),
                entity.getMachineManufacturer(), entity.getMachineModel(), entity.getCustomerIdValue(), entity.getPcrTargetHours(), entity.getStatus().name(),
                supplierOrganizationId, supplierLegalName, lastDeliveredAt);
    }
}
