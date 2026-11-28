package com.innovacorp.reliant.platform.billing.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.billing.domain.model.events.SubscriptionActivatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Internal application-layer handler for the {@link SubscriptionActivatedEvent} domain event.
 */
@Service("billingSubscriptionActivatedEventHandler")
public class SubscriptionActivatedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(SubscriptionActivatedEventHandler.class);

    @EventListener
    public void on(SubscriptionActivatedEvent event) {
        LOGGER.info("Subscription {} activated for organization {} on plan {}", event.subscriptionId(), event.organizationId(), event.planId());
    }
}
