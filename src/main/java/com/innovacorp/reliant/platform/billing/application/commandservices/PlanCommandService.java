package com.innovacorp.reliant.platform.billing.application.commandservices;

import com.innovacorp.reliant.platform.billing.domain.model.commands.SeedPlansCommand;

public interface PlanCommandService {
    /** Idempotent: creates the plan of each segment that does not exist yet. */
    void handle(SeedPlansCommand command);
}
