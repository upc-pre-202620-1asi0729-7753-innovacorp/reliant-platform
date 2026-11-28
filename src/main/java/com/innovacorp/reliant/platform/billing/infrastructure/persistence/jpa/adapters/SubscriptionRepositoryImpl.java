package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.repositories.SubscriptionRepository;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.assemblers.SubscriptionPersistenceAssembler;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.repositories.SubscriptionPersistenceRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SubscriptionRepositoryImpl implements SubscriptionRepository {

    private final SubscriptionPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public SubscriptionRepositoryImpl(SubscriptionPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Subscription save(Subscription subscription) {
        boolean isNew = subscription.getId() == null;
        var saved = SubscriptionPersistenceAssembler.toDomainFromPersistence(
                persistenceRepository.save(SubscriptionPersistenceAssembler.toPersistenceFromDomain(subscription)));
        if (isNew && saved.isActive()) {
            saved.onActivated();
        }
        domainEventPublisher.publishAndClearEvents(saved);
        return saved;
    }

    @Override
    public Optional<Subscription> findById(Long id) {
        return persistenceRepository.findById(id).map(SubscriptionPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Subscription> findAllByOrganizationId(OrganizationId organizationId) {
        return persistenceRepository.findAllByOrganizationId(organizationId).stream().map(SubscriptionPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public Optional<Subscription> findActiveByOrganizationId(OrganizationId organizationId) {
        return persistenceRepository.findActiveByOrganizationId(organizationId).map(SubscriptionPersistenceAssembler::toDomainFromPersistence);
    }
}
