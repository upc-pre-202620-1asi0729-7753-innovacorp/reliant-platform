package com.innovacorp.reliant.platform.billing.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "PlanResponse")
public record PlanResource(Long id, String name, String planType, BigDecimal monthlyPriceAmount, String monthlyPriceCurrency,
                           int maxMonitoredSystems, int maxTrackedComponents) {
}
