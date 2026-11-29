package com.innovacorp.reliant.platform.equipment.domain.model.valueobjects;

/** Manufacturer data types (BOOL, DINT, REAL, STRING, ...) normalized to the four types Reliant understands (US10). */
public enum CanonicalDataType {
    BOOLEAN, INTEGER, REAL, STRING;

    public static CanonicalDataType fromManufacturerType(String dataType) {
        var type = dataType == null ? "" : dataType.trim().toUpperCase();
        if (type.startsWith("BOOL") || type.equals("BIT")) return BOOLEAN;
        if (type.equals("SINT") || type.equals("INT") || type.equals("DINT") || type.equals("LINT") || type.startsWith("UINT")
                || type.startsWith("UDINT") || type.startsWith("USINT") || type.equals("WORD") || type.equals("DWORD")) return INTEGER;
        if (type.equals("REAL") || type.equals("LREAL") || type.equals("FLOAT") || type.equals("DOUBLE")) return REAL;
        return STRING;
    }
}
