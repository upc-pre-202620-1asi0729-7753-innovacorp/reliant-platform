package com.innovacorp.reliant.platform.notifications.application.internal.commandservices;

import com.innovacorp.reliant.platform.notifications.application.commandservices.NewsletterSubscriptionCommandService;
import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.newsletter.NewsletterAudienceService;
import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.SubscribeToNewsletterCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.NewsletterSubscriptionStatus;
import com.innovacorp.reliant.platform.notifications.domain.repositories.NewsletterSubscriptionRepository;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registers a newsletter subscription in the Mailchimp audience (US49, TS18): 201 when subscribed, 409 when the e-mail
 * was already in the audience, 503 when Mailchimp is unavailable or not configured. Every attempt is stored.
 */
@Service
public class NewsletterSubscriptionCommandServiceImpl implements NewsletterSubscriptionCommandService {
    private final NewsletterSubscriptionRepository repository;
    private final NewsletterAudienceService audienceService;

    public NewsletterSubscriptionCommandServiceImpl(NewsletterSubscriptionRepository repository, NewsletterAudienceService audienceService) {
        this.repository = repository;
        this.audienceService = audienceService;
    }

    @Override
    @Transactional
    public Result<NewsletterSubscription, ApplicationError> handle(SubscribeToNewsletterCommand command) {
        NewsletterSubscription subscription;
        try {
            subscription = repository.findByEmail(command.email() == null ? "" : command.email().trim().toLowerCase())
                    .orElseGet(() -> NewsletterSubscription.requested(command.email(), command.source()));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("email", e.getMessage()));
        }
        if (subscription.getStatus() == NewsletterSubscriptionStatus.SUBSCRIBED) {
            return Result.failure(ApplicationError.conflict("newsletter-subscription", subscription.getEmail()));
        }
        var outcome = audienceService.subscribe(subscription.getEmail(), subscription.getSource());
        if (outcome.unavailable()) {
            subscription.markFailed(outcome.detail());
            repository.save(subscription);
            return Result.failure(ApplicationError.serviceUnavailable("Mailchimp", outcome.detail()));
        }
        if (outcome.alreadySubscribed()) {
            subscription.markAlreadySubscribed();
            repository.save(subscription);
            return Result.failure(ApplicationError.conflict("newsletter-subscription", subscription.getEmail()));
        }
        if (!outcome.subscribed()) {
            subscription.markFailed(outcome.detail());
            repository.save(subscription);
            return Result.failure(ApplicationError.validationError("email", outcome.detail()));
        }
        subscription.markSubscribed(outcome.memberId());
        return Result.success(repository.save(subscription));
    }
}
