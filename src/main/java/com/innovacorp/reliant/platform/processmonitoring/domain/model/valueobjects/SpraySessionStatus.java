package com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects;

/**
 * UNASSIGNED: opened automatically by telemetry that arrived while no session was active on the HVOF system (US57);
 * it keeps the readings until an operator assigns a recuperation and recipe, which turns it ACTIVE.
 */
public enum SpraySessionStatus { UNASSIGNED, ACTIVE, COMPLETED, ABORTED, INTERRUPTED }
