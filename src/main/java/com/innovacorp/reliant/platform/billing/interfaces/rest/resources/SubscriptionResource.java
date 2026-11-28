package com.innovacorp.reliant.platform.billing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "SubscriptionResponse")
public record SubscriptionResource(Long id, Long organizationId, Long planId, LocalDate startDate, LocalDate endDate, String status) {
}
