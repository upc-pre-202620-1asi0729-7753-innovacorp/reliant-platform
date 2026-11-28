package com.innovacorp.reliant.platform.billing.application.queryservices;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetSubscriptionByIdQuery;

import java.util.List;
import java.util.Optional;

public interface SubscriptionQueryService {
    List<Subscription> handle(GetAllSubscriptionsByOrganizationIdQuery query);

    Optional<Subscription> handle(GetSubscriptionByIdQuery query);
}
