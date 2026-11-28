package com.innovacorp.reliant.platform.billing.domain.model.aggregates;

import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.events.SubscriptionActivatedEvent;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.SubscriptionStatus;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Subscription aggregate root: an organization's contract with one plan for a period.
 * An organization has at most one ACTIVE subscription; subscribing to another plan cancels the current one.
 */
@Getter
public class Subscription extends AbstractDomainAggregateRoot<Subscription> {

    private Long id;
    private final OrganizationId organizationId;
    private final Long planId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private SubscriptionStatus status;

    public Subscription(Long id, OrganizationId organizationId, Long planId, LocalDate startDate, LocalDate endDate, SubscriptionStatus status) {
        if (planId == null || planId <= 0) throw new IllegalArgumentException("validation.subscription.plan-id.positive");
        if (startDate == null || endDate == null) throw new IllegalArgumentException("validation.subscription.period.required");
        if (!endDate.isAfter(startDate)) throw new IllegalArgumentException("validation.subscription.period.invalid");
        this.id = id;
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.planId = planId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public Subscription(CreateSubscriptionCommand c) {
        this(null, new OrganizationId(c.organizationId()), c.planId(), c.startDate(), c.endDate(), SubscriptionStatus.ACTIVE);
    }

    public static Subscription reconstitute(Long id, OrganizationId organizationId, Long planId, LocalDate startDate, LocalDate endDate, SubscriptionStatus status) {
        return new Subscription(id, organizationId, planId, startDate, endDate, status);
    }

    /** Called by the repository adapter once the id is known. Never on reconstitution. */
    public void onActivated() {
        registerDomainEvent(SubscriptionActivatedEvent.from(this));
    }

    /** Business rule: only an ACTIVE subscription can be cancelled (replaced by a new plan). */
    public void cancel() {
        if (status != SubscriptionStatus.ACTIVE) throw new IllegalStateException("Only active subscriptions can be cancelled");
        this.status = SubscriptionStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    public boolean isOwnedBy(Long organizationId) {
        return this.organizationId.organizationId().equals(organizationId);
    }

    public Long getOrganizationIdValue() {
        return organizationId.organizationId();
    }
}
