package com.innovacorp.reliant.platform.equipment.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(name = "DefineDerivedParametersRequest", description = "Replaces the derived parameters of a DRAFT recipe; send an empty list to remove them all.")
public record DefineDerivedParametersResource(
        @NotNull @Valid List<DerivedParameterResource> derivedParameters
) {
}
