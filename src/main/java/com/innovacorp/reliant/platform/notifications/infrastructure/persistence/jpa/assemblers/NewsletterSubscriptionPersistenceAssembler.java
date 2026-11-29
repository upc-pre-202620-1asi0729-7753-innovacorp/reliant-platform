package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities.NewsletterSubscriptionPersistenceEntity;

public final class NewsletterSubscriptionPersistenceAssembler {
    private NewsletterSubscriptionPersistenceAssembler() {
    }

    public static NewsletterSubscription toDomainFromPersistence(NewsletterSubscriptionPersistenceEntity e) {
        if (e == null) return null;
        return NewsletterSubscription.reconstitute(e.getId(), e.getEmail(), e.getSource(), e.getStatus(), e.getProviderMemberId(), e.getFailureReason());
    }

    public static NewsletterSubscriptionPersistenceEntity toPersistenceFromDomain(NewsletterSubscription s) {
        if (s == null) return null;
        var e = new NewsletterSubscriptionPersistenceEntity();
        if (s.getId() != null) {
            e.setId(s.getId());
        }
        e.setEmail(s.getEmail());
        e.setSource(s.getSource());
        e.setStatus(s.getStatus());
        e.setProviderMemberId(s.getProviderMemberId());
        e.setFailureReason(s.getFailureReason());
        return e;
    }
}
