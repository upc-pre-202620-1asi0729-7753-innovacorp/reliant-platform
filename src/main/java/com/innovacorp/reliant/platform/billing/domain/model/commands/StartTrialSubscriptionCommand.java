package com.innovacorp.reliant.platform.billing.domain.model.commands;

/**
 * Command to give a newly registered organization a 30-day trial on the plan of its segment.
 * Idempotent: nothing happens when the organization already has an active subscription.
 */
public record StartTrialSubscriptionCommand(Long organizationId, String organizationType) {
}
