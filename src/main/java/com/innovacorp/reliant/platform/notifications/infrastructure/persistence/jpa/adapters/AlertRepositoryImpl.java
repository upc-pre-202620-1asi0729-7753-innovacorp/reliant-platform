package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertSeverity;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.notifications.domain.repositories.AlertRepository;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.assemblers.AlertPersistenceAssembler;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.repositories.AlertPersistenceRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AlertRepositoryImpl implements AlertRepository {
    private final AlertPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public AlertRepositoryImpl(AlertPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Alert save(Alert alert) {
        boolean isNew = alert.getId() == null;
        var saved = AlertPersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(AlertPersistenceAssembler.toPersistenceFromDomain(alert)));
        if (isNew) {
            saved.onRaised();
        }
        domainEventPublisher.publishAndClearEvents(saved);
        return saved;
    }

    @Override
    public Optional<Alert> findById(Long id) {
        return persistenceRepository.findById(id).map(AlertPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Alert> findAllByOrganizationId(OrganizationId organizationId, AlertStatus status) {
        return persistenceRepository.findAllByOrganizationId(organizationId, status).stream().map(AlertPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public boolean existsPendingByDedupeKey(OrganizationId organizationId, String dedupeKey) {
        return persistenceRepository.countPendingByDedupeKey(organizationId, dedupeKey, AlertStatus.ATTENDED) > 0;
    }

    @Override
    public List<Alert> findAllGeneratedCritical() {
        return persistenceRepository.findAllByStatusAndSeverity(AlertStatus.GENERATED, AlertSeverity.CRITICAL).stream().map(AlertPersistenceAssembler::toDomainFromPersistence).toList();
    }
}
