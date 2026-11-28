package com.innovacorp.reliant.platform.billing.application.commandservices;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.commands.StartTrialSubscriptionCommand;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

public interface SubscriptionCommandService {
    Result<Subscription, ApplicationError> handle(CreateSubscriptionCommand command);

    /** Reaction to OrganizationRegisteredIntegrationEvent; idempotent. */
    void handle(StartTrialSubscriptionCommand command);
}
