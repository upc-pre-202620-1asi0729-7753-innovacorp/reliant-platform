package com.innovacorp.reliant.platform.notifications.application.internal.queryservices;

import com.innovacorp.reliant.platform.notifications.application.queryservices.AlertQueryService;
import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAlertByIdQuery;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAllAlertsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.notifications.domain.repositories.AlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AlertQueryServiceImpl implements AlertQueryService {
    private final AlertRepository alertRepository;

    public AlertQueryServiceImpl(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @Override
    public List<Alert> handle(GetAllAlertsByOrganizationIdQuery query) {
        return alertRepository.findAllByOrganizationId(query.organizationId(), query.status());
    }

    @Override
    public Optional<Alert> handle(GetAlertByIdQuery query) {
        return alertRepository.findById(query.alertId());
    }
}
