package com.innovacorp.reliant.platform.processmonitoring.infrastructure.persistence.jpa.converters;

import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.RecuperationId;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class RecuperationIdPersistenceConverter implements AttributeConverter<RecuperationId, Long> {

    @Override
    public Long convertToDatabaseColumn(RecuperationId attribute) {
        // UNASSIGNED sessions have no recuperation; the column is NOT NULL in deployed databases, so 0 is the "none" sentinel.
        return attribute == null ? 0L : attribute.recuperationId();
    }

    @Override
    public RecuperationId convertToEntityAttribute(Long dbData) {
        return dbData == null || dbData == 0L ? null : new RecuperationId(dbData);
    }
}
