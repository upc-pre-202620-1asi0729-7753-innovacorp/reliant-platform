package com.innovacorp.reliant.platform.billing.domain.model.queries;

import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

public record GetAllSubscriptionsByOrganizationIdQuery(OrganizationId organizationId) {
}