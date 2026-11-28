package com.innovacorp.reliant.platform.billing.domain.model.events;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;

/**
 * Domain event published when a subscription is persisted as ACTIVE. Internal to the billing bounded context.
 */
public record SubscriptionActivatedEvent(Long subscriptionId, Long organizationId, Long planId) {

    public static SubscriptionActivatedEvent from(Subscription subscription) {
        return new SubscriptionActivatedEvent(subscription.getId(), subscription.getOrganizationIdValue(), subscription.getPlanId());
    }
}
