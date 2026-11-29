package com.innovacorp.reliant.platform.equipment.interfaces.rest.transform;

import com.innovacorp.reliant.platform.equipment.domain.model.commands.ImportControllerTagsCommand;
import com.innovacorp.reliant.platform.equipment.interfaces.rest.resources.ImportControllerTagsResource;

public final class ImportControllerTagsCommandFromResourceAssembler {
    private ImportControllerTagsCommandFromResourceAssembler() {
    }

    public static ImportControllerTagsCommand toCommandFromResource(Long hvofSystemId, Long controllerId, ImportControllerTagsResource resource) {
        return new ImportControllerTagsCommand(hvofSystemId, controllerId, resource.tags().stream()
                .map(t -> new ImportControllerTagsCommand.ControllerTagItem(t.tagName(), t.dataType(), t.description()))
                .toList());
    }
}
