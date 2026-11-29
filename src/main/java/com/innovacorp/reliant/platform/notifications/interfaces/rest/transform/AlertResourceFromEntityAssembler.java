package com.innovacorp.reliant.platform.notifications.interfaces.rest.transform;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.interfaces.rest.resources.AlertResource;

public final class AlertResourceFromEntityAssembler {
    private AlertResourceFromEntityAssembler() {
    }

    public static AlertResource toResourceFromEntity(Alert a) {
        return new AlertResource(a.getId(), a.getOrganizationIdValue(), a.getKind().name(), a.getSeverity().name(), a.getTitle(), a.getMessage(), a.getHvofSystemId(),
                a.getSpraySessionId(), a.getFaultCaseId(), a.getParameter(), a.getValue(), a.getRaisedAt(), a.getStatus().name(), a.getAttendedByUserId(),
                a.getAttendedAt(), a.getEscalatedAt(), a.getEmailDeliveryStatus().name(), a.getEmailRecipients());
    }
}
