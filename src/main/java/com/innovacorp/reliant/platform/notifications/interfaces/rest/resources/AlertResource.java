package com.innovacorp.reliant.platform.notifications.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(name = "AlertResponse")
public record AlertResource(Long id, Long organizationId,
                            @Schema(allowableValues = {"PARAMETER_DEVIATION", "CRITICAL_FAULT", "RECURRING_PATTERN", "RECIPE_MISMATCH", "UNASSIGNED_SESSION", "PREMATURE_FAILURE"}) String kind,
                            @Schema(allowableValues = {"WARNING", "CRITICAL"}) String severity,
                            String title, String message, Long hvofSystemId, Long spraySessionId, Long faultCaseId, String parameter, Double value,
                            Date raisedAt,
                            @Schema(allowableValues = {"GENERATED", "ATTENDED", "ESCALATED"}) String status,
                            Long attendedByUserId, Date attendedAt, Date escalatedAt,
                            @Schema(allowableValues = {"NOT_REQUESTED", "SENT", "FAILED"}) String emailDeliveryStatus, int emailRecipients) {
}
