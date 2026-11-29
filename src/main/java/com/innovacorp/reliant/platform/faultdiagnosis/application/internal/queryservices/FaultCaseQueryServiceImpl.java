package com.innovacorp.reliant.platform.faultdiagnosis.application.internal.queryservices;

import com.innovacorp.reliant.platform.faultdiagnosis.application.queryservices.FaultCaseQueryService;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.aggregates.FaultCase;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetAllFaultCasesByOrganizationIdQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetFaultCaseByIdQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.FaultCaseStatus;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetRecurringPatternsQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.queries.GetFaultFrequencyQuery;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.repositories.FaultCaseRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FaultCaseQueryServiceImpl implements FaultCaseQueryService {
    private final FaultCaseRepository caseRepository;
    private final CurrentUserProvider currentUserProvider;

    public FaultCaseQueryServiceImpl(FaultCaseRepository caseRepository, CurrentUserProvider currentUserProvider) {
        this.caseRepository = caseRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public List<FaultCase> handle(GetAllFaultCasesByOrganizationIdQuery query) {
        return caseRepository.findAllByOrganizationId(query.organizationId(), query.spraySessionId(), query.status());
    }

    /** Cases of another tenant are reported as not found. */
    @Override
    public Optional<FaultCase> handle(GetFaultCaseByIdQuery query) {
        var organizationId = currentUserProvider.current().organizationId();
        return caseRepository.findById(query.faultCaseId()).filter(c -> c.isOwnedBy(organizationId));
    }

    @Override
    public List<FaultFrequencyEntry> handle(GetFaultFrequencyQuery query) {
        var since = query.fromEpochMillis() == null ? 0L : query.fromEpochMillis();
        var cases = caseRepository.findAllByOrganizationIdSince(query.organizationId(), since).stream()
                .filter(c -> query.toEpochMillis() == null || c.getEpochMillis() <= query.toEpochMillis())
                .toList();
        return group(cases, 0);
    }

    @Override
    public List<FaultFrequencyEntry> handle(GetRecurringPatternsQuery query) {
        var since = System.currentTimeMillis() - query.periodDays() * 86_400_000L;
        var cases = caseRepository.findAllByOrganizationIdSince(query.organizationId(), since);
        return group(cases, query.threshold()).stream().filter(FaultFrequencyEntry::recurring).toList();
    }

    /** Groups cases by (HVOF system, parameter, band), most frequent first; a group is recurring when it reaches the threshold (0 = never). */
    private static List<FaultFrequencyEntry> group(List<FaultCase> cases, int threshold) {
        var groups = new java.util.LinkedHashMap<String, List<FaultCase>>();
        for (var c : cases) {
            groups.computeIfAbsent(c.getHvofSystemIdValue() + "|" + c.getParameter() + "|" + c.getBand().name(), k -> new java.util.ArrayList<>()).add(c);
        }
        return groups.values().stream()
                .map(list -> {
                    var first = list.getFirst();
                    return new FaultFrequencyEntry(first.getHvofSystemIdValue(), first.getParameter(), first.getBand().name().toLowerCase(), list.size(),
                            list.stream().filter(c -> c.getStatus() == FaultCaseStatus.OPEN).count(),
                            list.stream().mapToLong(FaultCase::getEpochMillis).max().orElse(0L),
                            (threshold > 0 && list.size() >= threshold) || list.stream().anyMatch(FaultCase::isRecurring),
                            list.stream().map(FaultCase::getId).toList());
                })
                .sorted(java.util.Comparator.comparingLong(FaultFrequencyEntry::cases).reversed())
                .toList();
    }
}
