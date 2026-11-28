package com.innovacorp.reliant.platform.billing.application.internal.queryservices;

import com.innovacorp.reliant.platform.billing.application.queryservices.SubscriptionQueryService;
import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetAllSubscriptionsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetSubscriptionByIdQuery;
import com.innovacorp.reliant.platform.billing.domain.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionQueryServiceImpl implements SubscriptionQueryService {
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionQueryServiceImpl(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<Subscription> handle(GetAllSubscriptionsByOrganizationIdQuery query) {
        return subscriptionRepository.findAllByOrganizationId(query.organizationId());
    }

    @Override
    public Optional<Subscription> handle(GetSubscriptionByIdQuery query) {
        return subscriptionRepository.findById(query.subscriptionId());
    }
}
