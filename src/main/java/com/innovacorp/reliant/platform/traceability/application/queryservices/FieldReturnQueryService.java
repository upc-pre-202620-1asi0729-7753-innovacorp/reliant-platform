package com.innovacorp.reliant.platform.traceability.application.queryservices;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllFieldReturnsByComponentIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetFieldReturnByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetPcrComplianceQuery;

import java.util.List;
import java.util.Optional;

public interface FieldReturnQueryService {
    Optional<FieldReturn> handle(GetFieldReturnByIdQuery query);

    List<FieldReturn> handle(GetAllFieldReturnsByComponentIdQuery query);

    List<PcrComplianceEntry> handle(GetPcrComplianceQuery query);

    /** One row of the PCR compliance report: a group (supplier, machine model or component type) with its indicators. */
    record PcrComplianceEntry(String groupKey, String groupLabel, long totalReturned, long achievedPcr, long prematureFailures, long notEvaluable,
                              double complianceRate, double averageServiceLifeHours) {
    }
}
