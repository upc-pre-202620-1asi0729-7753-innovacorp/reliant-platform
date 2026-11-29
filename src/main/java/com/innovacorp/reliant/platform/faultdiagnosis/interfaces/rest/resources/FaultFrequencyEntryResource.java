package com.innovacorp.reliant.platform.faultdiagnosis.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "FaultFrequencyEntryResponse", description = "Cases of one HVOF system / parameter / band, most frequent first (US38); recurring when the group reached the threshold (US29)")
public record FaultFrequencyEntryResource(Long hvofSystemId, String parameter, String band, long cases, long openCases, long lastEpochMillis, boolean recurring,
                                          List<Long> faultCaseIds) {
}
