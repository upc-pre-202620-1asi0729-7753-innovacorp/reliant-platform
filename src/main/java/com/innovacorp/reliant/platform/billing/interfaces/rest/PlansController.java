package com.innovacorp.reliant.platform.billing.interfaces.rest;

import com.innovacorp.reliant.platform.billing.application.queryservices.PlanQueryService;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetAllPlansQuery;
import com.innovacorp.reliant.platform.billing.domain.model.queries.GetPlanByIdQuery;
import com.innovacorp.reliant.platform.billing.interfaces.rest.resources.PlanResource;
import com.innovacorp.reliant.platform.billing.interfaces.rest.transform.PlanResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/plans", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Plans", description = "Plan catalog endpoints")
public class PlansController {
    private final PlanQueryService queryService;

    public PlansController(PlanQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "Get all plans", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plans retrieved", content = @Content(schema = @Schema(implementation = PlanResource.class)))
    })
    public ResponseEntity<List<PlanResource>> getAllPlans(@RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var plans = queryService.handle(new GetAllPlansQuery());
        return ResponseEntity.ok(plans.stream().map(PlanResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    @GetMapping("/{planId}")
    @Operation(summary = "Get a plan by id", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plan found", content = @Content(schema = @Schema(implementation = PlanResource.class))),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<?> getPlanById(@PathVariable Long planId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var plan = queryService.handle(new GetPlanByIdQuery(planId));
        if (plan.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("plan", planId.toString()));
        }
        return ResponseEntity.ok(PlanResourceFromEntityAssembler.toResourceFromEntity(plan.get()));
    }
}
