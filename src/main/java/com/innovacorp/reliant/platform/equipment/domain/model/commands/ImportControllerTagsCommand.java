package com.innovacorp.reliant.platform.equipment.domain.model.commands;

import java.util.List;

/** Imports (or refreshes) the tag catalog of a controller. Tags already mapped keep their mapping. */
public record ImportControllerTagsCommand(Long hvofSystemId, Long controllerId, List<ControllerTagItem> tags) {

    public record ControllerTagItem(String tagName, String dataType, String description) {
    }
}
