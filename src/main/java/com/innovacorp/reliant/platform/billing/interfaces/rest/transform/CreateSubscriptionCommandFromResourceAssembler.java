package com.innovacorp.reliant.platform.billing.interfaces.rest.transform;

import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.CreateSubscriptionResource;

public class CreateSubscriptionCommandFromResourceAssembler {
    /** organizationId is null on purpose: the command service fills it from the authenticated user. */
    public static CreateSubscriptionCommand toCommandFromResource(CreateSubscriptionResource r) {
        return new CreateSubscriptionCommand(null, r.planId(), r.startDate(), r.endDate());
    }
}
