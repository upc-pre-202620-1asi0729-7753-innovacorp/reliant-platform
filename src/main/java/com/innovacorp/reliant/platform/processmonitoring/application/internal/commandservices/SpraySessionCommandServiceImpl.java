package com.innovacorp.reliant.platform.processmonitoring.application.internal.commandservices;

import com.innovacorp.reliant.platform.processmonitoring.application.commandservices.SpraySessionCommandService;
import com.innovacorp.reliant.platform.processmonitoring.application.internal.outboundservices.acl.ExternalEquipmentService;
import com.innovacorp.reliant.platform.processmonitoring.application.internal.outboundservices.acl.ExternalTraceabilityService;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.aggregates.SpraySession;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.commands.*;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.entities.ProcessReading;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.entities.SprayPass;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecuperationId;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RoleParameter;
import com.innovacorp.reliant.platform.processmonitoring.domain.repositories.ProcessReadingRepository;
import com.innovacorp.reliant.platform.processmonitoring.domain.repositories.SpraySessionRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUser;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SpraySessionCommandServiceImpl implements SpraySessionCommandService {
    private final SpraySessionRepository sessionRepository;
    private final ProcessReadingRepository readingRepository;
    private final ExternalEquipmentService externalEquipmentService;
    private final ExternalTraceabilityService externalTraceabilityService;
    private final CurrentUserProvider currentUserProvider;

    public SpraySessionCommandServiceImpl(SpraySessionRepository sessionRepository, ProcessReadingRepository readingRepository,
                                          ExternalEquipmentService externalEquipmentService, ExternalTraceabilityService externalTraceabilityService,
                                          CurrentUserProvider currentUserProvider) {
        this.sessionRepository = sessionRepository;
        this.readingRepository = readingRepository;
        this.externalEquipmentService = externalEquipmentService;
        this.externalTraceabilityService = externalTraceabilityService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public Result<SpraySession, ApplicationError> handle(StartSpraySessionCommand command) {
        var currentUser = currentUserProvider.current();
        var systemOrganizationId = externalEquipmentService.fetchHvofSystemOrganizationId(command.hvofSystemId());
        if (systemOrganizationId == 0L) {
            return Result.failure(ApplicationError.notFound("hvof-system", String.valueOf(command.hvofSystemId())));
        }
        if (!systemOrganizationId.equals(currentUser.organizationId())) {
            return Result.failure(forbidden("The HVOF system belongs to another organization"));
        }
        var recuperationOrganizationId = externalTraceabilityService.fetchRecuperationSupplierOrganizationId(command.recuperationId());
        if (recuperationOrganizationId == 0L || !recuperationOrganizationId.equals(currentUser.organizationId())) {
            return Result.failure(ApplicationError.notFound("recuperation", String.valueOf(command.recuperationId())));
        }
        var systemStatus = externalEquipmentService.fetchHvofSystemStatus(command.hvofSystemId());
        if (!"ACTIVE".equals(systemStatus)) {
            return Result.failure(ApplicationError.businessRuleViolation("hvof-system-status", "The HVOF system is " + systemStatus + "; sessions can only start on an ACTIVE system"));
        }
        var bands = externalEquipmentService.fetchActiveRecipeBands(command.hvofSystemId(), command.recipeNumber());
        if (bands.isEmpty()) {
            return Result.failure(ApplicationError.businessRuleViolation("active-recipe", "Recipe " + command.recipeNumber() + " is not ACTIVE for this HVOF system"));
        }
        try {
            var session = new SpraySession(new OrganizationId(currentUser.organizationId()), new HvofSystemId(command.hvofSystemId()),
                    new RecuperationId(command.recuperationId()), currentUser.userId(), command.recipeNumber(), command.timeZone(), bands);
            // Saving publishes SpraySessionStartedEvent; Traceability links the session to the recuperation by reacting to it.
            var saved = sessionRepository.save(session);
            // US56: warn when the recipe does not apply to the component type of the recuperation (the warning travels as an event).
            var componentType = externalTraceabilityService.fetchRecuperationComponentType(command.recuperationId());
            var applicableTypes = externalEquipmentService.fetchActiveRecipeApplicableComponentTypes(command.hvofSystemId(), command.recipeNumber());
            if (!componentType.isBlank() && !applicableTypes.isEmpty() && applicableTypes.stream().noneMatch(t -> t.equalsIgnoreCase(componentType))) {
                saved.flagRecipeNotApplicable();
                saved = sessionRepository.save(saved);
            }
            return Result.success(saved);
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("SpraySession", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Spray session start", e.getMessage()));
        }
    }

    @Override
    public Result<SpraySession, ApplicationError> handle(CompleteSpraySessionCommand command) {
        return transition(command.spraySessionId(), session -> session.complete(), "Spray session completion");
    }

    @Override
    public Result<SpraySession, ApplicationError> handle(AbortSpraySessionCommand command) {
        return transition(command.spraySessionId(), session -> session.abort(command.reason()), "Spray session abortion");
    }

    @Override
    @Transactional
    public Result<List<ProcessReading>, ApplicationError> handle(IngestProcessReadingsCommand command) {
        var owned = ownedSession(command.spraySessionId());
        if (owned.isFailure()) return Result.failure(((Result.Failure<SpraySession, ApplicationError>) owned).error());
        var session = ((Result.Success<SpraySession, ApplicationError>) owned).value();
        if (!session.acceptsReadings()) {
            return Result.failure(ApplicationError.businessRuleViolation("session-status", "The spray session is not active"));
        }
        return ingestInto(session, command.readings());
    }

    @Override
    @Transactional
    public Result<List<ProcessReading>, ApplicationError> handle(IngestTelemetryCommand command) {
        var currentUser = currentUserProvider.current();
        var systemOrganizationId = externalEquipmentService.fetchHvofSystemOrganizationId(command.hvofSystemId());
        if (systemOrganizationId == 0L) {
            return Result.failure(ApplicationError.notFound("hvof-system", String.valueOf(command.hvofSystemId())));
        }
        if (!systemOrganizationId.equals(currentUser.organizationId())) {
            return Result.failure(forbidden("The HVOF system belongs to another organization"));
        }
        var session = sessionRepository.findOpenByHvofSystemId(new HvofSystemId(command.hvofSystemId()))
                .orElseGet(() -> sessionRepository.save(SpraySession.unassigned(new OrganizationId(currentUser.organizationId()),
                        new HvofSystemId(command.hvofSystemId()), currentUser.userId(), command.timeZone())));
        return ingestInto(session, command.readings());
    }

    /**
     * Shared ingestion: role parameters are interpreted (RECIPE_NUMBER verifies the recipe, SPRAY_ACTIVE delimits passes),
     * the rest are classified against the frozen bands, and the derived parameters of the recipe are computed from the batch.
     */
    private Result<List<ProcessReading>, ApplicationError> ingestInto(SpraySession session, List<IngestProcessReadingsCommand.ReadingItem> items) {
        try {
            var readings = new java.util.ArrayList<ProcessReading>();
            for (var r : items) {
                if (RoleParameter.RECIPE_NUMBER.equals(r.parameter())) {
                    session.verifyControllerRecipe((int) Math.round(r.value()));
                } else if (RoleParameter.SPRAY_ACTIVE.equals(r.parameter())) {
                    session.trackSprayFlag(r.value() >= 0.5, java.time.Instant.ofEpochMilli(r.epochMillis()));
                } else {
                    readings.add(session.classify(r.epochMillis(), r.plcClockOffsetMillis() == null ? 0L : r.plcClockOffsetMillis(), r.tagPath(), r.parameter(),
                            r.subsystemId(), r.partId(), r.value()));
                }
            }
            readings.addAll(deriveFromBatch(session, readings));
            var saved = readingRepository.saveAll(readings);
            sessionRepository.save(session);   // publishes the events registered while classifying and verifying
            return Result.success(saved);
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("session-status", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("ProcessReading", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Readings ingestion", e.getMessage()));
        }
    }

    /** US55: for each derived parameter of the ACTIVE recipe whose two operands are in the batch, records the computed value as a derived reading. */
    private List<ProcessReading> deriveFromBatch(SpraySession session, List<ProcessReading> batch) {
        if (!session.isActive() || batch.isEmpty()) return List.of();
        var derived = new java.util.ArrayList<ProcessReading>();
        for (var spec : externalEquipmentService.fetchActiveRecipeDerivedParameters(session.getHvofSystemIdValue(), session.getRecipeNumber())) {
            var left = latestValue(batch, spec.leftParameter());
            var right = latestValue(batch, spec.rightParameter());
            if (left.isEmpty() || right.isEmpty()) continue;
            var value = spec.evaluate(left.get().getValue(), right.get().getValue());
            if (Double.isNaN(value) || Double.isInfinite(value)) continue;
            var epoch = Math.max(left.get().getEpochMillis(), right.get().getEpochMillis());
            derived.add(session.derive(epoch, spec.name(), value, spec.unitSymbol()));
        }
        return derived;
    }

    private static Optional<ProcessReading> latestValue(List<ProcessReading> batch, String parameter) {
        return batch.stream().filter(r -> r.getParameter().equals(parameter)).max(java.util.Comparator.comparingLong(ProcessReading::getEpochMillis));
    }

    @Override
    @Transactional
    public Result<SpraySession, ApplicationError> handle(AssignSpraySessionCommand command) {
        var currentUser = currentUserProvider.current();
        var owned = ownedSession(command.spraySessionId());
        if (owned.isFailure()) return owned;
        var session = ((Result.Success<SpraySession, ApplicationError>) owned).value();
        var recuperationOrganizationId = externalTraceabilityService.fetchRecuperationSupplierOrganizationId(command.recuperationId());
        if (recuperationOrganizationId == 0L || !recuperationOrganizationId.equals(currentUser.organizationId())) {
            return Result.failure(ApplicationError.notFound("recuperation", String.valueOf(command.recuperationId())));
        }
        var bands = externalEquipmentService.fetchActiveRecipeBands(session.getHvofSystemIdValue(), command.recipeNumber());
        if (bands.isEmpty()) {
            return Result.failure(ApplicationError.businessRuleViolation("active-recipe", "Recipe " + command.recipeNumber() + " is not ACTIVE for this HVOF system"));
        }
        try {
            session.assign(new RecuperationId(command.recuperationId()), command.recipeNumber(), bands);
            // Saving publishes SpraySessionStartedEvent, so Traceability links the session exactly as for an operator-started one.
            return Result.success(sessionRepository.save(session));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("session-status", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("SpraySession", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Spray session assignment", e.getMessage()));
        }
    }

    @Override
    public Result<SprayPass, ApplicationError> handle(RegisterSprayPassCommand command) {
        var owned = ownedActiveSession(command.spraySessionId());
        if (owned.isFailure()) return Result.failure(((Result.Failure<SpraySession, ApplicationError>) owned).error());
        var session = ((Result.Success<SpraySession, ApplicationError>) owned).value();
        try {
            var pass = session.registerPass(command.passNumber(), command.startedAt(), command.endedAt());
            var saved = sessionRepository.save(session);
            return saved.getPasses().stream().filter(p -> p.getPassNumber() == pass.getPassNumber()).findFirst()
                    .<Result<SprayPass, ApplicationError>>map(Result::success)
                    .orElseGet(() -> Result.failure(ApplicationError.unexpected("pass-registration", "Pass not found after save")));
        } catch (IllegalStateException e) {
            return e.getMessage().contains("already exists")
                    ? Result.failure(ApplicationError.conflict("spray-pass", String.valueOf(command.passNumber())))
                    : Result.failure(ApplicationError.businessRuleViolation("session-status", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("SprayPass", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Pass registration", e.getMessage()));
        }
    }

    private Result<SpraySession, ApplicationError> transition(Long spraySessionId, java.util.function.Consumer<SpraySession> action, String context) {
        var owned = ownedSession(spraySessionId);
        if (owned.isFailure()) return owned;
        var session = ((Result.Success<SpraySession, ApplicationError>) owned).value();
        try {
            action.accept(session);
            return Result.success(sessionRepository.save(session));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("session-status", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("SpraySession", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected(context, e.getMessage()));
        }
    }

    private Result<SpraySession, ApplicationError> ownedSession(Long spraySessionId) {
        CurrentUser currentUser = currentUserProvider.current();
        Optional<SpraySession> session = sessionRepository.findById(spraySessionId);
        if (session.isEmpty() || !session.get().getOrganizationIdValue().equals(currentUser.organizationId())) {
            return Result.failure(ApplicationError.notFound("spray-session", String.valueOf(spraySessionId)));
        }
        return Result.success(session.get());
    }

    private Result<SpraySession, ApplicationError> ownedActiveSession(Long spraySessionId) {
        var owned = ownedSession(spraySessionId);
        if (owned.isFailure()) return owned;
        var session = ((Result.Success<SpraySession, ApplicationError>) owned).value();
        if (!session.isActive()) {
            return Result.failure(ApplicationError.businessRuleViolation("session-status", "The spray session is not active"));
        }
        return owned;
    }

    private static ApplicationError forbidden(String reason) {
        return new ApplicationError("ACCESS_FORBIDDEN", "Access forbidden", reason);
    }
}