package com.innovacorp.reliant.platform.billing.domain.repositories;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {
    Subscription save(Subscription subscription);

    Optional<Subscription> findById(Long id);

    List<Subscription> findAllByOrganizationId(OrganizationId organizationId);

    Optional<Subscription> findActiveByOrganizationId(OrganizationId organizationId);
}
