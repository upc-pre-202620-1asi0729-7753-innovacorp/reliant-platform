package com.innovacorp.reliant.platform.equipment.domain.model.commands;

/**
 * Confirms or corrects the mapping of a controller tag (US11). {@code role} OTHER marks the tag as ignored;
 * ANALOG_READING requires {@code parameter} and {@code unitSymbol}.
 */
public record ConfirmTagMappingCommand(Long hvofSystemId, Long controllerId, Long tagId, String role, Long subsystemId, String parameter,
                                       String unitSymbol, Long confirmedByUserId) {
}
