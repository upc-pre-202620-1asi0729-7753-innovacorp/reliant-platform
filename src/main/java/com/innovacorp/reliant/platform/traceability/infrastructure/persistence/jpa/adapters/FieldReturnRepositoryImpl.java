package com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.adapters;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.repositories.FieldReturnRepository;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.assemblers.FieldReturnPersistenceAssembler;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.repositories.FieldReturnPersistenceRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.events.DomainEventPublisher;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FieldReturnRepositoryImpl implements FieldReturnRepository {
    private final FieldReturnPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public FieldReturnRepositoryImpl(FieldReturnPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public FieldReturn save(FieldReturn fieldReturn) {
        boolean isNew = fieldReturn.getId() == null;
        var saved = FieldReturnPersistenceAssembler.toDomainFromPersistence(persistenceRepository.save(FieldReturnPersistenceAssembler.toPersistenceFromDomain(fieldReturn)));
        if (isNew) {
            saved.onRegistered();
        }
        domainEventPublisher.publishAndClearEvents(saved);
        return saved;
    }

    @Override
    public Optional<FieldReturn> findById(Long id) {
        return persistenceRepository.findById(id).map(FieldReturnPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<FieldReturn> findAllByComponentId(ComponentId componentId) {
        return persistenceRepository.findAllByComponentId(componentId).stream().map(FieldReturnPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public List<FieldReturn> findAllBySupplierOrganizationId(OrganizationId supplierOrganizationId) {
        return persistenceRepository.findAllBySupplierOrganizationId(supplierOrganizationId).stream().map(FieldReturnPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public List<FieldReturn> findAllByAssetOwnerOrganizationId(Long assetOwnerOrganizationId) {
        return persistenceRepository.findAllByAssetOwnerOrganizationId(assetOwnerOrganizationId).stream().map(FieldReturnPersistenceAssembler::toDomainFromPersistence).toList();
    }
}
