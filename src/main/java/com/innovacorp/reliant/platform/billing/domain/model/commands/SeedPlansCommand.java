package com.innovacorp.reliant.platform.billing.domain.model.commands;

/**
 * Command to seed the plan catalog (idempotent: only the plan types that are missing are created).
 */
public record SeedPlansCommand() {
}
