package com.innovacorp.reliant.platform.reporting.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

@Schema(name = "ShareReportTemplateRequest", example = "{\"visibility\": \"SHARED\", \"sharedWithUserIds\": [4, 7]}")
public record ShareReportTemplateResource(
        @NotBlank(message = "{validation.not-blank}") @Pattern(regexp = "(?i)PRIVATE|ORGANIZATION|SHARED")
        @Schema(example = "ORGANIZATION", allowableValues = {"PRIVATE", "ORGANIZATION", "SHARED"}) String visibility,
        @Schema(description = "Users of the organization allowed to use the template when visibility is SHARED", nullable = true) List<Long> sharedWithUserIds
) {
}
