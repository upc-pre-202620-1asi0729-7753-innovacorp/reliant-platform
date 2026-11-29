package com.innovacorp.reliant.platform.reporting.domain.model.commands;

import java.util.List;

/** Changes the visibility of a template; {@code sharedWithUserIds} only matters for SHARED (US61). */
public record ShareReportTemplateCommand(Long reportTemplateId, String visibility, List<Long> sharedWithUserIds) {
}
