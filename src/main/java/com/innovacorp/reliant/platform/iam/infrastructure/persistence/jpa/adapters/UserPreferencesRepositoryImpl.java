package com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.repositories.UserPreferencesRepository;
import com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.assemblers.UserPreferencesPersistenceAssembler;
import com.innovacorp.reliant.platform.iam.infrastructure.persistence.jpa.repositories.UserPreferencesPersistenceRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserPreferencesRepositoryImpl implements UserPreferencesRepository {
    private final UserPreferencesPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public UserPreferencesRepositoryImpl(UserPreferencesPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public UserPreferences save(UserPreferences preferences) {
        var saved = UserPreferencesPersistenceAssembler.toDomainFromPersistence(
                persistenceRepository.save(UserPreferencesPersistenceAssembler.toPersistenceFromDomain(preferences)));
        domainEventPublisher.publishAndClearEvents(saved);
        return saved;
    }

    @Override
    public Optional<UserPreferences> findByUserId(Long userId) {
        return persistenceRepository.findByUserId(userId).map(UserPreferencesPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<UserPreferences> findAllByOrganizationId(OrganizationId organizationId) {
        return persistenceRepository.findAllByOrganizationId(organizationId).stream().map(UserPreferencesPersistenceAssembler::toDomainFromPersistence).toList();
    }
}
