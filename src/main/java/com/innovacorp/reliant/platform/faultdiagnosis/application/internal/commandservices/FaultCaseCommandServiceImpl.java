package com.innovacorp.reliant.platform.faultdiagnosis.application.internal.commandservices;

import com.innovacorp.reliant.platform.faultdiagnosis.application.commandservices.FaultCaseCommandService;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.aggregates.FaultCase;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.commands.AcknowledgeFaultCaseCommand;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.commands.OpenFaultCaseCommand;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.commands.ResolveFaultCaseCommand;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.FaultBand;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.SpraySessionId;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.valueobjects.UserId;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.repositories.FaultCaseRepository;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.repositories.FaultRuleRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FaultCaseCommandServiceImpl implements FaultCaseCommandService {
    private final FaultCaseRepository caseRepository;
    private final FaultRuleRepository ruleRepository;
    private final CurrentUserProvider currentUserProvider;
    private final int recurrenceThreshold;
    private final int recurrencePeriodDays;

    public FaultCaseCommandServiceImpl(FaultCaseRepository caseRepository, FaultRuleRepository ruleRepository, CurrentUserProvider currentUserProvider,
                                       @Value("${faultdiagnosis.recurrence.threshold:3}") int recurrenceThreshold,
                                       @Value("${faultdiagnosis.recurrence.period-days:30}") int recurrencePeriodDays) {
        this.caseRepository = caseRepository;
        this.ruleRepository = ruleRepository;
        this.currentUserProvider = currentUserProvider;
        this.recurrenceThreshold = recurrenceThreshold;
        this.recurrencePeriodDays = recurrencePeriodDays;
    }

    @Override
    public Optional<FaultCase> handle(OpenFaultCaseCommand command) {
        var organizationId = new OrganizationId(command.organizationId());
        var band = FaultBand.fromString(command.band());
        var spraySessionId = new SpraySessionId(command.spraySessionId());

        // The organization's rules were seeded when it registered (OrganizationRegisteredIntegrationEvent); no rule, no case.
        var rule = ruleRepository.findByOrganizationIdAndParameterAndBand(organizationId, command.parameter(), band);
        if (rule.isEmpty()) return Optional.empty();

        var latest = caseRepository.findLatestBySpraySessionIdAndParameterAndBand(spraySessionId, command.parameter(), band);
        var cooldownMillis = rule.get().getCooldownSeconds() * 1000L;
        if (latest.isPresent() && command.epochMillis() - latest.get().getEpochMillis() < cooldownMillis) return Optional.empty();

        var hvofSystemId = new HvofSystemId(command.hvofSystemId());
        var faultCase = FaultCase.open(organizationId, spraySessionId, hvofSystemId, command.parameter(), band, command.value(), command.epochMillis(), rule.get());
        // US29: this case plus the ones of the same system/parameter/band in the period; reaching the threshold marks the pattern as recurring.
        var since = command.epochMillis() - recurrencePeriodDays * 86_400_000L;
        var occurrences = (int) caseRepository.countByHvofSystemIdAndParameterAndBandSince(hvofSystemId, command.parameter(), band, since) + 1;
        if (occurrences == recurrenceThreshold) {
            faultCase.markRecurring(occurrences, recurrencePeriodDays);
        } else {
            faultCase.withOccurrences(occurrences, recurrencePeriodDays);
        }
        return Optional.of(caseRepository.save(faultCase));
    }

    @Override
    public Result<FaultCase, ApplicationError> handle(AcknowledgeFaultCaseCommand command) {
        var currentUser = currentUserProvider.current();
        var faultCase = caseRepository.findById(command.faultCaseId()).filter(c -> c.isOwnedBy(currentUser.organizationId()));
        if (faultCase.isEmpty()) {
            return Result.failure(ApplicationError.notFound("fault-case", String.valueOf(command.faultCaseId())));
        }
        try {
            faultCase.get().acknowledge(new UserId(currentUser.userId()));
            return Result.success(caseRepository.save(faultCase.get()));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("fault-case-acknowledgement", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Fault case acknowledgement", e.getMessage()));
        }
    }

    @Override
    public Result<FaultCase, ApplicationError> handle(ResolveFaultCaseCommand command) {
        var currentUser = currentUserProvider.current();
        var faultCase = caseRepository.findById(command.faultCaseId()).filter(c -> c.isOwnedBy(currentUser.organizationId()));
        if (faultCase.isEmpty()) {
            return Result.failure(ApplicationError.notFound("fault-case", String.valueOf(command.faultCaseId())));
        }
        try {
            faultCase.get().resolve(new UserId(currentUser.userId()), command.resolutionNotes());
            return Result.success(caseRepository.save(faultCase.get()));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("fault-case-resolution", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Fault case resolution", e.getMessage()));
        }
    }
}