package com.innovacorp.reliant.platform.billing.application.internal.commandservices;

import com.innovacorp.reliant.platform.billing.application.commandservices.SubscriptionCommandService;
import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.commands.StartTrialSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.SubscriptionStatus;
import com.innovacorp.reliant.platform.billing.domain.repositories.PlanRepository;
import com.innovacorp.reliant.platform.billing.domain.repositories.SubscriptionRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Subscription Command Service Implementation.
 * The organization comes from the authenticated user; the plan must serve the organization's segment.
 */
@Service
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {
    private static final int TRIAL_DAYS = 30;

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final CurrentUserProvider currentUserProvider;

    public SubscriptionCommandServiceImpl(SubscriptionRepository subscriptionRepository, PlanRepository planRepository, CurrentUserProvider currentUserProvider) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public Result<Subscription, ApplicationError> handle(CreateSubscriptionCommand command) {
        var currentUser = currentUserProvider.current();
        if (!currentUser.hasRole("ROLE_ORG_ADMIN")) {
            return Result.failure(new ApplicationError("ACCESS_FORBIDDEN", "Access forbidden", "Only organization administrators manage the subscription"));
        }
        var organizationId = new OrganizationId(currentUser.organizationId());
        var plan = planRepository.findById(command.planId());
        if (plan.isEmpty()) {
            return Result.failure(ApplicationError.notFound("plan", String.valueOf(command.planId())));
        }
        if (!plan.get().serves(PlanType.forOrganizationType(currentUser.organizationType()))) {
            return Result.failure(ApplicationError.businessRuleViolation("plan-segment", "The plan does not serve the organization's segment"));
        }
        try {
            var subscription = new Subscription(new CreateSubscriptionCommand(currentUser.organizationId(), command.planId(), command.startDate(), command.endDate()));
            subscriptionRepository.findActiveByOrganizationId(organizationId).ifPresent(active -> {
                active.cancel();
                subscriptionRepository.save(active);
            });
            return Result.success(subscriptionRepository.save(subscription));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("Subscription", e.getMessage()));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("subscription-status", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Subscription creation", e.getMessage()));
        }
    }

    @Override
    @Transactional
    public void handle(StartTrialSubscriptionCommand command) {
        var organizationId = new OrganizationId(command.organizationId());
        if (subscriptionRepository.findActiveByOrganizationId(organizationId).isPresent()) return;
        var plan = planRepository.findByPlanType(PlanType.forOrganizationType(command.organizationType()));
        if (plan.isEmpty()) return;
        var today = LocalDate.now();
        var trial = new Subscription(null, organizationId, plan.get().getId(), today, today.plusDays(TRIAL_DAYS), SubscriptionStatus.ACTIVE);
        subscriptionRepository.save(trial);
    }
}
