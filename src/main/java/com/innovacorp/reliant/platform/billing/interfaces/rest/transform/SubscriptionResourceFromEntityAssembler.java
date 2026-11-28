package com.innovacorp.reliant.platform.billing.interfaces.rest.transform;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.SubscriptionResource;

public class SubscriptionResourceFromEntityAssembler {
    public static SubscriptionResource toResourceFromEntity(Subscription s) {
        return new SubscriptionResource(s.getId(), s.getOrganizationIdValue(), s.getPlanId(), s.getStartDate(), s.getEndDate(), s.getStatus().name());
    }
}
