package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;
import com.innovacorp.reliant.platform.notifications.domain.repositories.NewsletterSubscriptionRepository;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.assemblers.NewsletterSubscriptionPersistenceAssembler;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.repositories.NewsletterSubscriptionPersistenceRepository;
import com.innovacorp.reliant.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class NewsletterSubscriptionRepositoryImpl implements NewsletterSubscriptionRepository {
    private final NewsletterSubscriptionPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public NewsletterSubscriptionRepositoryImpl(NewsletterSubscriptionPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public NewsletterSubscription save(NewsletterSubscription subscription) {
        var saved = NewsletterSubscriptionPersistenceAssembler.toDomainFromPersistence(
                persistenceRepository.save(NewsletterSubscriptionPersistenceAssembler.toPersistenceFromDomain(subscription)));
        domainEventPublisher.publishAndClearEvents(saved);
        return saved;
    }

    @Override
    public Optional<NewsletterSubscription> findByEmail(String email) {
        return persistenceRepository.findByEmail(email).map(NewsletterSubscriptionPersistenceAssembler::toDomainFromPersistence);
    }
}
