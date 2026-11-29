package com.innovacorp.reliant.platform.faultdiagnosis.application.queryservices;

import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.aggregates.FaultCase;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetAllFaultCasesByOrganizationIdQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetFaultCaseByIdQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetFaultFrequencyQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetRecurringPatternsQuery;

import java.util.List;
import java.util.Optional;

public interface FaultCaseQueryService {
    List<FaultCase> handle(GetAllFaultCasesByOrganizationIdQuery query);

    Optional<FaultCase> handle(GetFaultCaseByIdQuery query);

    List<FaultFrequencyEntry> handle(GetFaultFrequencyQuery query);

    List<FaultFrequencyEntry> handle(GetRecurringPatternsQuery query);

    /** Cases of one HVOF system / parameter / band: how many, the latest one and whether the group is a recurring pattern. */
    record FaultFrequencyEntry(Long hvofSystemId, String parameter, String band, long cases, long openCases, long lastEpochMillis, boolean recurring,
                               List<Long> faultCaseIds) {
    }
}
