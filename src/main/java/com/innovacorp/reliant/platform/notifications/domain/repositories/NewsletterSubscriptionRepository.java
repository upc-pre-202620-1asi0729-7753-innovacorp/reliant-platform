package com.innovacorp.reliant.platform.notifications.domain.repositories;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;

import java.util.Optional;

public interface NewsletterSubscriptionRepository {
    NewsletterSubscription save(NewsletterSubscription subscription);

    Optional<NewsletterSubscription> findByEmail(String email);
}
