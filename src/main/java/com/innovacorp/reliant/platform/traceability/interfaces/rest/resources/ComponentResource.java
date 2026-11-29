package com.innovacorp.reliant.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "ComponentResponse")
public record ComponentResource(Long id, String serialNumber, String partNumber, String componentType, String machineManufacturer,
                                String machineModel, Long customerId, Integer pcrTargetHours, String status,
                                @Schema(description = "Supplier that recovers the component (US39)") Long supplierOrganizationId,
                                @Schema(description = "Legal name of the supplier (US39)") String supplierLegalName,
                                @Schema(description = "Completion date of the latest completed recuperation, i.e. the last delivery (US39)") LocalDate lastDeliveredAt) {
}
