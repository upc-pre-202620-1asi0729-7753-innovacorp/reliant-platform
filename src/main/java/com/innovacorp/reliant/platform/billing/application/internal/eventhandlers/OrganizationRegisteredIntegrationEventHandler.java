package com.innovacorp.reliant.platform.billing.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.billing.application.commandservices.SubscriptionCommandService;
import com.innovacorp.reliant.platform.billing.domain.model.commands.StartTrialSubscriptionCommand;
import com.innovacorp.reliant.platform.iam.interfaces.events.OrganizationRegisteredIntegrationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Application-layer event handler for {@link OrganizationRegisteredIntegrationEvent}.
 *
 * <p>Every organization that signs up gets a 30-day trial on the plan of its segment, so the web application shows
 * an active subscription from the first sign-in. Idempotent, and a failure is logged and never thrown.</p>
 */
@Service("billingOrganizationRegisteredIntegrationEventHandler")
public class OrganizationRegisteredIntegrationEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrganizationRegisteredIntegrationEventHandler.class);
    private final SubscriptionCommandService subscriptionCommandService;

    public OrganizationRegisteredIntegrationEventHandler(SubscriptionCommandService subscriptionCommandService) {
        this.subscriptionCommandService = subscriptionCommandService;
    }

    @EventListener
    public void on(OrganizationRegisteredIntegrationEvent event) {
        try {
            subscriptionCommandService.handle(new StartTrialSubscriptionCommand(event.organizationId(), event.organizationType()));
            LOGGER.info("Trial subscription started for organization {} ({})", event.organizationId(), event.legalName());
        } catch (Exception e) {
            LOGGER.warn("Failed to start the trial subscription of organization {}: {}", event.organizationId(), e.getMessage());
        }
    }
}
