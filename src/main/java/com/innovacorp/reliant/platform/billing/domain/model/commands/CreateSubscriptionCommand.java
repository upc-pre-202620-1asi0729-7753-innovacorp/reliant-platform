package com.innovacorp.reliant.platform.billing.domain.model.commands;

import java.time.LocalDate;

/**
 * Command to subscribe an organization to a plan for a period. Replaces the organization's active subscription, if any.
 */
public record CreateSubscriptionCommand(Long organizationId, Long planId, LocalDate startDate, LocalDate endDate) {
}
