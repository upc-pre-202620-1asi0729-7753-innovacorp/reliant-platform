package com.innovacorp.reliant.platform.processmonitoring.interfaces.rest;

import com.innovacorp.reliant.platform.processmonitoring.application.commandservices.SpraySessionCommandService;
import com.innovacorp.reliant.platform.processmonitoring.application.queryservices.SpraySessionQueryService;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.commands.IngestProcessReadingsCommand;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.commands.IngestTelemetryCommand;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.queries.GetAllSpraySessionsByHvofSystemIdQuery;
import com.innovacorp.reliant.platform.processmonitoring.domain.model.valueobjects.HvofSystemId;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.resources.IngestProcessReadingResource;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.resources.ProcessReadingResource;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.resources.SpraySessionResource;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.transform.ProcessReadingResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.processmonitoring.interfaces.rest.transform.SpraySessionResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * Spray sessions and telemetry addressed to an HVOF system (nested resource of {@code /hvof-systems}).
 * The telemetry client (gateway or simulator) only knows the system it is connected to, never the session.
 */
@RestController
@RequestMapping(value = "/api/v1/hvof-systems/{hvofSystemId}", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Spray Sessions", description = "Spray session monitoring endpoints")
public class HvofSystemSpraySessionsController {
    private final SpraySessionCommandService commandService;
    private final SpraySessionQueryService queryService;
    private final CurrentUserProvider currentUserProvider;

    public HvofSystemSpraySessionsController(SpraySessionCommandService commandService, SpraySessionQueryService queryService, CurrentUserProvider currentUserProvider) {
        this.commandService = commandService;
        this.queryService = queryService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/spray-sessions")
    @Operation(summary = "Get the session history of an HVOF system",
            description = "Most recent first; optional period with from/to as ISO-8601 instants (US24). Sessions of other organizations are not listed.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessions retrieved", content = @Content(schema = @Schema(implementation = SpraySessionResource.class)))
    })
    public ResponseEntity<List<SpraySessionResource>> getSpraySessionsByHvofSystemId(
            @PathVariable Long hvofSystemId,
            @Parameter(example = "2026-11-01T00:00:00Z") @RequestParam(required = false) Instant from,
            @Parameter(example = "2026-11-30T23:59:59Z") @RequestParam(required = false) Instant to,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var organizationId = currentUserProvider.current().organizationId();
        var sessions = queryService.handle(new GetAllSpraySessionsByHvofSystemIdQuery(new HvofSystemId(hvofSystemId), from, to)).stream()
                .filter(s -> s.getOrganizationIdValue().equals(organizationId))
                .toList();
        return ResponseEntity.ok(sessions.stream().map(SpraySessionResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    @PostMapping("/readings")
    @Operation(summary = "Ingest telemetry for an HVOF system",
            description = "Entry point of the telemetry client (US52). Readings go to the ACTIVE session of the system or, when there is none, to a new UNASSIGNED session (US57). "
                    + "Parameters named recipe_number and spray_active are interpreted as controller roles (US56, US57); parameters without a band in the recipe are stored as pending mapping.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Readings ingested", content = @Content(schema = @Schema(implementation = ProcessReadingResource.class))),
            @ApiResponse(responseCode = "403", description = "HVOF system of another organization"),
            @ApiResponse(responseCode = "404", description = "HVOF system not found")
    })
    public ResponseEntity<?> ingestTelemetry(@PathVariable Long hvofSystemId,
                                             @RequestParam(required = false) String timeZone,
                                             @RequestBody List<@Valid IngestProcessReadingResource> resources,
                                             @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var items = resources.stream()
                .map(r -> new IngestProcessReadingsCommand.ReadingItem(r.epochMillis(), r.plcClockOffsetMillis(), r.tagPath(), r.parameter(), r.subsystemId(), r.partId(), r.value()))
                .toList();
        var result = commandService.handle(new IngestTelemetryCommand(hvofSystemId, timeZone, items));
        return ResponseEntityAssembler.toResponseEntityFromResult(result,
                readings -> readings.stream().map(ProcessReadingResourceFromEntityAssembler::toResourceFromEntity).toList(), HttpStatus.CREATED);
    }
}
