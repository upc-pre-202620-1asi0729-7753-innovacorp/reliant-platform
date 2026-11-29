package com.innovacorp.reliant.platform.notifications.application.queryservices;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAlertByIdQuery;
import com.innovacorp.reliant.platform.notifications.domain.model.queries.GetAllAlertsByOrganizationIdQuery;

import java.util.List;
import java.util.Optional;

public interface AlertQueryService {
    List<Alert> handle(GetAllAlertsByOrganizationIdQuery query);

    Optional<Alert> handle(GetAlertByIdQuery query);
}
