package com.innovacorp.reliant.platform.equipment.interfaces.rest.transform;

import com.innovacorp.reliant.platform.equipment.domain.model.entities.ControllerTag;
import com.innovacorp.reliant.platform.equipment.interfaces.rest.resources.ControllerTagResource;

public final class ControllerTagResourceFromEntityAssembler {
    private ControllerTagResourceFromEntityAssembler() {
    }

    public static ControllerTagResource toResourceFromEntity(ControllerTag tag, Long hvofSystemId, Long controllerId) {
        return new ControllerTagResource(tag.getId(), hvofSystemId, controllerId, tag.getTagName(), tag.getDataType(), tag.getCanonicalType().name(),
                tag.getDescription(), tag.getStatus().name(), tag.getRole().name(), tag.getSubsystemId(), tag.getParameter(), tag.getUnitSymbol(),
                tag.getConfirmedByUserId());
    }
}
