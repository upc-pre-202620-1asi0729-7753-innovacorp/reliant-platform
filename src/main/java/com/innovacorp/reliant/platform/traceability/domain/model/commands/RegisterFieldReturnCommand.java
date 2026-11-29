package com.innovacorp.reliant.platform.traceability.domain.model.commands;

import java.time.LocalDate;

/** Registers that a recovered component came back from the field (US40). */
public record RegisterFieldReturnCommand(Long componentId, Integer hourmeterAtReturn, LocalDate returnedAt, String reason) {
}
