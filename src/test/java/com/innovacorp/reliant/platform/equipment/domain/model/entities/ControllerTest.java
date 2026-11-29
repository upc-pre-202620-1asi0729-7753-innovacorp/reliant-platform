package com.innovacorp.reliant.platform.equipment.domain.model.entities;

import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.CanonicalDataType;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.DeviceType;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.NetworkEndpoint;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagMappingStatus;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagRole;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    private Controller plc() {
        return Controller.reconstitute(10L, 1, DeviceType.PLC, "CLX-5580-001", "Rockwell", "1756-L83E", "1756-L83E",
                new NetworkEndpoint("192.168.10.21", 44818, 0, 0), null, null, List.of());
    }

    @Test
    void importNormalizesTypesProposesRolesAndKeepsConfirmedMappings() {
        var controller = plc();
        var oxygen = new ControllerTag("FDR.Oxygen_Flow", "REAL", "Oxygen flow", 3L);
        var recipe = new ControllerTag("HVOF.Recipe_Number", "DINT", "Loaded recipe", null);
        var spray = new ControllerTag("HVOF.Spray_On", "BOOL", "Gun firing", null);
        controller.importTags(List.of(oxygen, recipe, spray));

        assertEquals(CanonicalDataType.REAL, oxygen.getCanonicalType());
        assertEquals(TagRole.ANALOG_READING, oxygen.getRole());
        assertEquals(3L, oxygen.getSubsystemId());
        assertEquals(TagRole.RECIPE_NUMBER, recipe.getRole());
        assertEquals(TagRole.SPRAY_ACTIVE, spray.getRole());
        assertEquals(TagMappingStatus.DISCOVERED, oxygen.getStatus());

        controller.importTags(List.of(new ControllerTag("fdr.oxygen_flow", "REAL", "duplicate by name", null)));
        assertEquals(3, controller.getTags().size());
    }

    @Test
    void confirmingAnAnalogReadingNeedsParameterAndUnitAndRecordsTheUser() {
        var controller = plc();
        var tag = ControllerTag.reconstitute(5L, "FDR.Oxygen_Flow", "REAL", "", TagMappingStatus.DISCOVERED, TagRole.ANALOG_READING, null, null, null, null);
        controller.importTags(List.of(tag));

        var exception = assertThrows(IllegalArgumentException.class, () -> controller.confirmMapping(5L, TagRole.ANALOG_READING, 3L, "oxygen_flow", "", 9L));
        assertEquals("validation.controller-tag.unit-symbol.blank", exception.getMessage());

        controller.confirmMapping(5L, TagRole.ANALOG_READING, 3L, "oxygen_flow", "lpm", 9L);
        assertEquals(TagMappingStatus.MAPPED, tag.getStatus());
        assertEquals(9L, tag.getConfirmedByUserId());
    }

    @Test
    void twoTagsCannotFeedTheSameParameter() {
        var controller = plc();
        var first = ControllerTag.reconstitute(5L, "FDR.Oxygen_Flow", "REAL", "", TagMappingStatus.MAPPED, TagRole.ANALOG_READING, 3L, "oxygen_flow", "lpm", 9L);
        var second = ControllerTag.reconstitute(6L, "FDR.Oxygen_Flow_2", "REAL", "", TagMappingStatus.DISCOVERED, TagRole.ANALOG_READING, null, null, null, null);
        controller.importTags(List.of(first, second));

        assertThrows(IllegalStateException.class, () -> controller.confirmMapping(6L, TagRole.ANALOG_READING, 3L, "oxygen_flow", "lpm", 9L));
        controller.confirmMapping(6L, TagRole.OTHER, null, null, null, 9L);
        assertEquals(TagMappingStatus.IGNORED, second.getStatus());
    }
}
