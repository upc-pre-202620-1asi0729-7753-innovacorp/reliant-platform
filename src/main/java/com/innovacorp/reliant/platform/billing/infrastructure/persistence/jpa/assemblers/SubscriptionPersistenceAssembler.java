package com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.infrastructure.persistence.jpa.entities.SubscriptionPersistenceEntity;

public final class SubscriptionPersistenceAssembler {

    private SubscriptionPersistenceAssembler() {
    }

    public static Subscription toDomainFromPersistence(SubscriptionPersistenceEntity e) {
        if (e == null) return null;
        return Subscription.reconstitute(e.getId(), e.getOrganizationId(), e.getPlanId(), e.getStartDate(), e.getEndDate(), e.getStatus());
    }

    public static SubscriptionPersistenceEntity toPersistenceFromDomain(Subscription s) {
        if (s == null) return null;
        var e = new SubscriptionPersistenceEntity();
        if (s.getId() != null) {
            e.setId(s.getId());
        }
        e.setOrganizationId(s.getOrganizationId());
        e.setPlanId(s.getPlanId());
        e.setStartDate(s.getStartDate());
        e.setEndDate(s.getEndDate());
        e.setStatus(s.getStatus());
        return e;
    }
}
