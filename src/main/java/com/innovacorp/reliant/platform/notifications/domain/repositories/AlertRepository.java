package com.innovacorp.reliant.platform.notifications.domain.repositories;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

import java.util.List;
import java.util.Optional;

public interface AlertRepository {
    Alert save(Alert alert);

    Optional<Alert> findById(Long id);

    List<Alert> findAllByOrganizationId(OrganizationId organizationId, AlertStatus status);

    boolean existsPendingByDedupeKey(OrganizationId organizationId, String dedupeKey);

    List<Alert> findAllGeneratedCritical();
}
