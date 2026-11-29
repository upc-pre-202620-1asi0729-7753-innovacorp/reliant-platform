package com.innovacorp.reliant.platform.notifications.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "NewsletterSubscriptionResponse")
public record NewsletterSubscriptionResource(Long id, String email, String source,
                                             @Schema(allowableValues = {"SUBSCRIBED", "ALREADY_SUBSCRIBED", "FAILED"}) String status) {
}
