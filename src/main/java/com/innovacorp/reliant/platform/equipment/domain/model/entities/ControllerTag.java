package com.innovacorp.reliant.platform.equipment.domain.model.entities;

import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.CanonicalDataType;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagMappingStatus;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagRole;
import lombok.Getter;

/**
 * A tag of the controller's catalog (the name the PLC program gives to a value) and what it means to Reliant: the
 * subsystem it belongs to, the process parameter (or role) it feeds and its unit. The import proposes a mapping from
 * the manufacturer type and the tag name (US10); the supervisor confirms or corrects it (US11).
 */
@Getter
public class ControllerTag {
    private Long id;
    private final String tagName;
    private final String dataType;
    private final CanonicalDataType canonicalType;
    private final String description;
    private TagMappingStatus status;
    private TagRole role;
    private Long subsystemId;
    private String parameter;
    private String unitSymbol;
    private Long confirmedByUserId;

    public ControllerTag(String tagName, String dataType, String description, Long proposedSubsystemId) {
        if (tagName == null || tagName.isBlank()) throw new IllegalArgumentException("validation.controller-tag.name.blank");
        if (dataType == null || dataType.isBlank()) throw new IllegalArgumentException("validation.controller-tag.data-type.blank");
        this.tagName = tagName.trim();
        this.dataType = dataType.trim().toUpperCase();
        this.canonicalType = CanonicalDataType.fromManufacturerType(dataType);
        this.description = description == null ? "" : description.trim();
        this.status = TagMappingStatus.DISCOVERED;
        this.role = TagRole.propose(this.canonicalType, this.tagName);
        this.subsystemId = proposedSubsystemId;
    }

    public static ControllerTag reconstitute(Long id, String tagName, String dataType, String description, TagMappingStatus status, TagRole role,
                                             Long subsystemId, String parameter, String unitSymbol, Long confirmedByUserId) {
        var tag = new ControllerTag(tagName, dataType, description, subsystemId);
        tag.id = id;
        tag.status = status;
        tag.role = role == null ? tag.role : role;
        tag.parameter = parameter;
        tag.unitSymbol = unitSymbol;
        tag.confirmedByUserId = confirmedByUserId;
        return tag;
    }

    /**
     * Confirms (or corrects) the mapping. An ANALOG_READING needs the process parameter and its unit; a role tag
     * (RECIPE_NUMBER, SPRAY_ACTIVE, STATUS_FLAG) needs no parameter. The confirming user is recorded.
     */
    public void confirm(TagRole role, Long subsystemId, String parameter, String unitSymbol, Long confirmedByUserId) {
        if (role == null) throw new IllegalArgumentException("validation.tag-role.invalid");
        if (role == TagRole.ANALOG_READING) {
            if (parameter == null || parameter.isBlank()) throw new IllegalArgumentException("validation.controller-tag.parameter.blank");
            if (unitSymbol == null || unitSymbol.isBlank()) throw new IllegalArgumentException("validation.controller-tag.unit-symbol.blank");
            this.parameter = parameter.trim();
            this.unitSymbol = unitSymbol.trim();
        } else {
            this.parameter = role == TagRole.OTHER ? null : role.name().toLowerCase();
            this.unitSymbol = null;
        }
        this.role = role;
        this.subsystemId = subsystemId;
        this.confirmedByUserId = confirmedByUserId;
        this.status = role == TagRole.OTHER ? TagMappingStatus.IGNORED : TagMappingStatus.MAPPED;
    }

    public boolean isMapped() {
        return status == TagMappingStatus.MAPPED;
    }
}
