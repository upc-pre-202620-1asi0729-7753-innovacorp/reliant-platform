package com.innovacorp.reliant.platform.processmonitoring.domain.model.commands;

import java.util.List;

/**
 * Telemetry batch addressed to an HVOF system, not to a session (US52): the platform routes it to the active session
 * or opens an UNASSIGNED one.
 */
public record IngestTelemetryCommand(Long hvofSystemId, String timeZone, List<IngestProcessReadingsCommand.ReadingItem> readings) {
}
