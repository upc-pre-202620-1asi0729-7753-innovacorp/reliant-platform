package com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.assemblers;

import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.infrastructure.persistence.jpa.entities.AlertPersistenceEntity;

public final class AlertPersistenceAssembler {
    private AlertPersistenceAssembler() {
    }

    public static Alert toDomainFromPersistence(AlertPersistenceEntity e) {
        if (e == null) return null;
        return Alert.reconstitute(e.getId(), e.getOrganizationId(), e.getKind(), e.getSeverity(), e.getTitle(), e.getMessage(), e.getHvofSystemId(),
                e.getSpraySessionId(), e.getFaultCaseId(), e.getParameter(), e.getValue(), e.getDedupeKey(), e.getRaisedAt(), e.getStatus(),
                e.getAttendedByUserId(), e.getAttendedAt(), e.getEscalatedAt(), e.getEmailDeliveryStatus(), e.getEmailRecipients());
    }

    public static AlertPersistenceEntity toPersistenceFromDomain(Alert a) {
        if (a == null) return null;
        var e = new AlertPersistenceEntity();
        if (a.getId() != null) {
            e.setId(a.getId());
        }
        e.setOrganizationId(a.getOrganizationId());
        e.setKind(a.getKind());
        e.setSeverity(a.getSeverity());
        e.setTitle(a.getTitle());
        e.setMessage(a.getMessage());
        e.setHvofSystemId(a.getHvofSystemId());
        e.setSpraySessionId(a.getSpraySessionId());
        e.setFaultCaseId(a.getFaultCaseId());
        e.setParameter(a.getParameter());
        e.setValue(a.getValue());
        e.setDedupeKey(a.getDedupeKey());
        e.setRaisedAt(a.getRaisedAt());
        e.setStatus(a.getStatus());
        e.setAttendedByUserId(a.getAttendedByUserId());
        e.setAttendedAt(a.getAttendedAt());
        e.setEscalatedAt(a.getEscalatedAt());
        e.setEmailDeliveryStatus(a.getEmailDeliveryStatus());
        e.setEmailRecipients(a.getEmailRecipients());
        return e;
    }
}
