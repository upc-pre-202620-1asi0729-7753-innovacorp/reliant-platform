package com.innovacorp.reliant.platform.notifications.interfaces.rest.transform;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.NewsletterSubscription;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.resources.NewsletterSubscriptionResource;

public final class NewsletterSubscriptionResourceFromEntityAssembler {
    private NewsletterSubscriptionResourceFromEntityAssembler() {
    }

    public static NewsletterSubscriptionResource toResourceFromEntity(NewsletterSubscription s) {
        return new NewsletterSubscriptionResource(s.getId(), s.getEmail(), s.getSource(), s.getStatus().name());
    }
}
