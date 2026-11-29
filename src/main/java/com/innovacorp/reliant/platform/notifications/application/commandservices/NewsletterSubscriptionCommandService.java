package com.innovacorp.reliant.platform.notifications.application.commandservices;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.SubscribeToNewsletterCommand;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

public interface NewsletterSubscriptionCommandService {
    Result<NewsletterSubscription, ApplicationError> handle(SubscribeToNewsletterCommand command);
}
