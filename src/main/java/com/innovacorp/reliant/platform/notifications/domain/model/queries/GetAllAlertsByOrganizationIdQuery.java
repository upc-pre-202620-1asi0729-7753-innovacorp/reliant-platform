package com.innovacorp.reliant.platform.notifications.domain.model.queries;

import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.AlertStatus;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

public record GetAllAlertsByOrganizationIdQuery(OrganizationId organizationId, AlertStatus status) {
}
