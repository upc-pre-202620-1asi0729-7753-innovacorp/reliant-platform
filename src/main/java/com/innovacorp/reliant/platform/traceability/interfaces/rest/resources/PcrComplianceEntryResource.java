package com.innovacorp.reliant.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PcrComplianceEntryResponse", description = "One group of the PCR compliance report, ordered by compliance rate (US42)")
public record PcrComplianceEntryResource(String groupKey, String groupLabel, long totalReturned, long achievedPcr, long prematureFailures, long notEvaluable,
                                         @Schema(description = "achievedPcr / (achievedPcr + prematureFailures), 0..1") double complianceRate,
                                         double averageServiceLifeHours) {
}
