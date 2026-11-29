package com.innovacorp.reliant.platform.processmonitoring.domain.model.commands;

/** Turns an UNASSIGNED session into an ACTIVE one by giving it the recuperation and recipe it belongs to (US57). */
public record AssignSpraySessionCommand(Long spraySessionId, Long recuperationId, Integer recipeNumber) {
}
