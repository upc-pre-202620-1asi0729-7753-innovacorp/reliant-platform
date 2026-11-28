package com.innovacorp.reliant.platform.billing.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.billing.application.commandservices.PlanCommandService;
import com.innovacorp.reliant.platform.billing.domain.model.commands.SeedPlansCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Seeds the plan catalog when the application is ready (a lifecycle event of the runtime, not a domain event).
 * Explicit bean name: iam has a handler with the same simple name.
 */
@Service("billingApplicationReadyEventHandler")
@Slf4j
public class ApplicationReadyEventHandler {
    private final PlanCommandService planCommandService;

    public ApplicationReadyEventHandler(PlanCommandService planCommandService) {
        this.planCommandService = planCommandService;
    }

    @EventListener
    public void on(ApplicationReadyEvent event) {
        log.info("Verifying the plan catalog for {}", event.getApplicationContext().getId());
        planCommandService.handle(new SeedPlansCommand());
        log.info("Plan catalog verified");
    }
}
