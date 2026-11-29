package com.innovacorp.reliant.platform.traceability.interfaces.rest;

import com.innovacorp.reliant.platform.traceability.application.queryservices.FieldReturnQueryService;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetFieldReturnByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetPcrComplianceQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrComplianceGrouping;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.FieldReturnResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.PcrComplianceEntryResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.transform.FieldReturnResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Field returns and the PCR compliance report. Visible to the supplier that recovered the component and to the
 * asset owner linked to its customer.
 */
@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Field Returns", description = "Field returns and PCR compliance endpoints")
public class FieldReturnsController {
    private final FieldReturnQueryService queryService;
    private final CurrentUserProvider currentUserProvider;

    public FieldReturnsController(FieldReturnQueryService queryService, CurrentUserProvider currentUserProvider) {
        this.queryService = queryService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/field-returns/{fieldReturnId}")
    @Operation(summary = "Get a field return by id", description = "Includes the origin recuperation and spray sessions (US43).", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Field return found", content = @Content(schema = @Schema(implementation = FieldReturnResource.class))),
            @ApiResponse(responseCode = "404", description = "Field return not found or not visible")
    })
    public ResponseEntity<?> getFieldReturnById(@PathVariable Long fieldReturnId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var organizationId = currentUserProvider.current().organizationId();
        var fieldReturn = queryService.handle(new GetFieldReturnByIdQuery(fieldReturnId)).filter(f -> f.isVisibleTo(organizationId));
        if (fieldReturn.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("field-return", fieldReturnId.toString()));
        }
        return ResponseEntity.ok(FieldReturnResourceFromEntityAssembler.toResourceFromEntity(fieldReturn.get()));
    }

    @GetMapping("/pcr-compliance")
    @Operation(summary = "Get the PCR compliance report",
            description = "Field returns visible to the authenticated organization grouped by SUPPLIER (default), MACHINE_MODEL or COMPONENT_TYPE, ordered by compliance rate (US42). Optional period by returnedAt.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report computed", content = @Content(schema = @Schema(implementation = PcrComplianceEntryResource.class)))
    })
    public ResponseEntity<?> getPcrCompliance(@Parameter(example = "SUPPLIER") @RequestParam(required = false) String groupBy,
                                              @RequestParam(required = false) LocalDate from,
                                              @RequestParam(required = false) LocalDate to,
                                              @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var currentUser = currentUserProvider.current();
        PcrComplianceGrouping grouping;
        try {
            grouping = PcrComplianceGrouping.fromString(groupBy);
        } catch (IllegalArgumentException e) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.validationError("groupBy", e.getMessage()));
        }
        var entries = queryService.handle(new GetPcrComplianceQuery(currentUser.organizationId(), currentUser.isAssetOwner(), grouping, from, to));
        List<PcrComplianceEntryResource> body = entries.stream()
                .map(e -> new PcrComplianceEntryResource(e.groupKey(), e.groupLabel(), e.totalReturned(), e.achievedPcr(), e.prematureFailures(), e.notEvaluable(),
                        e.complianceRate(), e.averageServiceLifeHours()))
                .toList();
        return ResponseEntity.ok(body);
    }
}
