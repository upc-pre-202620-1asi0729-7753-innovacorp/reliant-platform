package com.innovacorp.reliant.platform.traceability.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "ComponentHistoryResponse", description = "Everything Traceability knows about a component, oldest first (US17): recuperations with their linked spray sessions, and field returns")
public record ComponentHistoryResource(ComponentResource component, List<RecuperationResource> recuperations, List<FieldReturnResource> fieldReturns) {
}
