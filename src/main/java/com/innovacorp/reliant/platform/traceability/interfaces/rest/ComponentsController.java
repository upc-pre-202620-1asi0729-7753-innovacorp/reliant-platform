package com.innovacorp.reliant.platform.traceability.interfaces.rest;

import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.innovacorp.reliant.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.innovacorp.reliant.platform.traceability.application.commandservices.FieldReturnCommandService;
import com.innovacorp.reliant.platform.traceability.application.commandservices.RecoveredComponentCommandService;
import com.innovacorp.reliant.platform.traceability.application.internal.outboundservices.acl.ExternalIamService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.CustomerQueryService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.FieldReturnQueryService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.RecoveredComponentQueryService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.RecuperationQueryService;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.Customer;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.RecoveredComponent;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.Recuperation;
import com.innovacorp.reliant.platform.traceability.domain.model.commands.RegisterFieldReturnCommand;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllComponentsByCustomerIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllComponentsVisibleToOrganizationQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllFieldReturnsByComponentIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllRecuperationsByCustomerIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetComponentByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetCustomerByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.RecuperationStatus;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.ComponentHistoryResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.ComponentResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.FieldReturnResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.RegisterComponentResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.resources.RegisterFieldReturnResource;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.transform.ComponentResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.transform.FieldReturnResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.transform.RecuperationResourceFromEntityAssembler;
import com.innovacorp.reliant.platform.traceability.interfaces.rest.transform.RegisterComponentCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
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

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/api/v1/components", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Components", description = "Recovered component management endpoints")
public class ComponentsController {
    private final RecoveredComponentCommandService componentCommandService;
    private final RecoveredComponentQueryService componentQueryService;
    private final CustomerQueryService customerQueryService;
    private final CurrentUserProvider currentUserProvider;
    private final RecuperationQueryService recuperationQueryService;
    private final FieldReturnCommandService fieldReturnCommandService;
    private final FieldReturnQueryService fieldReturnQueryService;
    private final ExternalIamService externalIamService;

    public ComponentsController(RecoveredComponentCommandService componentCommandService, RecoveredComponentQueryService componentQueryService,
                                CustomerQueryService customerQueryService, CurrentUserProvider currentUserProvider, RecuperationQueryService recuperationQueryService,
                                FieldReturnCommandService fieldReturnCommandService, FieldReturnQueryService fieldReturnQueryService, ExternalIamService externalIamService) {
        this.componentCommandService = componentCommandService;
        this.componentQueryService = componentQueryService;
        this.customerQueryService = customerQueryService;
        this.currentUserProvider = currentUserProvider;
        this.recuperationQueryService = recuperationQueryService;
        this.fieldReturnCommandService = fieldReturnCommandService;
        this.fieldReturnQueryService = fieldReturnQueryService;
        this.externalIamService = externalIamService;
    }

    @PostMapping
    @Operation(summary = "Register a component", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Component registered", content = @Content(schema = @Schema(implementation = ComponentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Not the supplier of the customer"),
            @ApiResponse(responseCode = "404", description = "Customer not found"),
            @ApiResponse(responseCode = "409", description = "Serial number already registered for the customer")
    })
    public ResponseEntity<?> registerComponent(@Valid @RequestBody RegisterComponentResource resource,
                                               @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var result = componentCommandService.handle(RegisterComponentCommandFromResourceAssembler.toCommandFromResource(resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, ComponentResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get components",
            description = "With customerId: the components of that customer. Without it: every component the organization may see — a supplier's customers' "
                    + "components, or the consolidated view of an asset owner across all its suppliers (US39), each with supplier, model and last delivery. "
                    + "Optional filters: serialNumber (US17), componentType, machineModel, supplierOrganizationId.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Components retrieved", content = @Content(schema = @Schema(implementation = ComponentResource.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found or not visible")
    })
    public ResponseEntity<?> getAllComponents(@RequestParam(required = false) Long customerId,
                                              @RequestParam(required = false) String serialNumber,
                                              @RequestParam(required = false) String componentType,
                                              @RequestParam(required = false) String machineModel,
                                              @RequestParam(required = false) Long supplierOrganizationId,
                                              @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var currentUser = currentUserProvider.current();
        List<RecoveredComponent> components;
        if (customerId != null) {
            var customer = customerQueryService.handle(new GetCustomerByIdQuery(customerId))
                    .filter(c -> c.isOwnedBy(currentUser.organizationId()) || c.isLinkedTo(currentUser.organizationId()));
            if (customer.isEmpty()) {
                return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("customer", customerId.toString()));
            }
            components = componentQueryService.handle(new GetAllComponentsByCustomerIdQuery(new CustomerId(customerId)));
        } else {
            components = componentQueryService.handle(new GetAllComponentsVisibleToOrganizationQuery(currentUser.organizationId(), currentUser.isAssetOwner(), serialNumber));
        }
        var resources = components.stream()
                .filter(c -> serialNumber == null || serialNumber.isBlank() || c.getSerialNumber().equalsIgnoreCase(serialNumber.trim()))
                .filter(c -> componentType == null || componentType.isBlank() || c.getComponentType().name().equalsIgnoreCase(componentType.trim()))
                .filter(c -> machineModel == null || machineModel.isBlank() || c.getMachineModel().equalsIgnoreCase(machineModel.trim()))
                .map(this::toConsolidatedResource)
                .filter(r -> supplierOrganizationId == null || supplierOrganizationId.equals(r.supplierOrganizationId()))
                .toList();
        return ResponseEntity.ok(resources);
    }

    /** Component with its supplier and last delivery (US39): the supplier is the owner of the component's customer. */
    private ComponentResource toConsolidatedResource(RecoveredComponent component) {
        var customer = customerQueryService.handle(new GetCustomerByIdQuery(component.getCustomerIdValue()));
        var supplierId = customer.map(Customer::getSupplierOrganizationIdValue).orElse(null);
        var supplierName = supplierId == null ? null : externalIamService.fetchOrganizationLegalNameById(supplierId).orElse(null);
        var lastDeliveredAt = customer.map(c -> recuperationQueryService.handle(new GetAllRecuperationsByCustomerIdQuery(new CustomerId(c.getId()))).stream()
                        .filter(r -> r.getComponentIdValue().equals(component.getId()) && r.getStatus() == RecuperationStatus.COMPLETED && r.getCompletedAt() != null)
                        .map(Recuperation::getCompletedAt)
                        .max(Comparator.naturalOrder()))
                .flatMap(o -> o)
                .orElse(null);
        return ComponentResourceFromEntityAssembler.toResourceFromEntity(component, supplierId, supplierName, lastDeliveredAt);
    }

    @GetMapping("/{componentId}")
    @Operation(summary = "Get a component by id", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Component found", content = @Content(schema = @Schema(implementation = ComponentResource.class))),
            @ApiResponse(responseCode = "404", description = "Component not found")
    })
    public ResponseEntity<?> getComponentById(@PathVariable Long componentId,
                                              @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var currentUser = currentUserProvider.current();
        var component = componentQueryService.handle(new GetComponentByIdQuery(componentId))
                .filter(c -> customerQueryService.handle(new GetCustomerByIdQuery(c.getCustomerIdValue()))
                        .map(customer -> customer.isOwnedBy(currentUser.organizationId()) || customer.isLinkedTo(currentUser.organizationId()))
                        .orElse(false));
        if (component.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("component", componentId.toString()));
        }
        return ResponseEntity.ok(ComponentResourceFromEntityAssembler.toResourceFromEntity(component.get()));
    }

    @GetMapping("/{componentId}/history")
    @Operation(summary = "Get the history of a component",
            description = "Recuperations (with their linked spray sessions) and field returns of the component, oldest first (US17). "
                    + "Sessions, fault cases and certificates are fetched from their own resources with the ids returned here.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "History retrieved", content = @Content(schema = @Schema(implementation = ComponentHistoryResource.class))),
            @ApiResponse(responseCode = "404", description = "Component not found")
    })
    public ResponseEntity<?> getComponentHistory(@PathVariable Long componentId,
                                                 @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var component = visibleComponent(componentId);
        if (component.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("component", componentId.toString()));
        }
        var recuperations = recuperationQueryService.handle(new GetAllRecuperationsByCustomerIdQuery(new CustomerId(component.get().getCustomerIdValue()))).stream()
                .filter(r -> r.getComponentIdValue().equals(componentId))
                .sorted(Comparator.comparing(Recuperation::getReceivedAt, Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(RecuperationResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        var fieldReturns = fieldReturnQueryService.handle(new GetAllFieldReturnsByComponentIdQuery(new ComponentId(componentId))).stream()
                .sorted(Comparator.comparing(f -> f.getReturnedAt()))
                .map(FieldReturnResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(new ComponentHistoryResource(toConsolidatedResource(component.get()), recuperations, fieldReturns));
    }

    @PostMapping("/{componentId}/field-returns")
    @Operation(summary = "Register a field return of a component",
            description = "The asset owner (or the supplier) reports the hourmeter reached and the reason (US40). The platform computes the service life against the "
                    + "hourmeter at delivery, evaluates the PCR target and, on a premature failure, notifies the supplier with the origin sessions (US43).",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Field return registered", content = @Content(schema = @Schema(implementation = FieldReturnResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid hourmeter or reason"),
            @ApiResponse(responseCode = "404", description = "Component not found"),
            @ApiResponse(responseCode = "422", description = "The component has no completed recuperation")
    })
    public ResponseEntity<?> registerFieldReturn(@PathVariable Long componentId, @Valid @RequestBody RegisterFieldReturnResource resource,
                                                 @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        var result = fieldReturnCommandService.handle(new RegisterFieldReturnCommand(componentId, resource.hourmeterAtReturn(), resource.returnedAt(), resource.reason()));
        return ResponseEntityAssembler.toResponseEntityFromResult(result, FieldReturnResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.CREATED);
    }

    @GetMapping("/{componentId}/field-returns")
    @Operation(summary = "Get the field returns of a component", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Field returns retrieved", content = @Content(schema = @Schema(implementation = FieldReturnResource.class))),
            @ApiResponse(responseCode = "404", description = "Component not found")
    })
    public ResponseEntity<?> getFieldReturns(@PathVariable Long componentId, @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        if (visibleComponent(componentId).isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(ApplicationError.notFound("component", componentId.toString()));
        }
        var fieldReturns = fieldReturnQueryService.handle(new GetAllFieldReturnsByComponentIdQuery(new ComponentId(componentId)));
        return ResponseEntity.ok(fieldReturns.stream().map(FieldReturnResourceFromEntityAssembler::toResourceFromEntity).toList());
    }

    private Optional<RecoveredComponent> visibleComponent(Long componentId) {
        var currentUser = currentUserProvider.current();
        return componentQueryService.handle(new GetComponentByIdQuery(componentId))
                .filter(c -> customerQueryService.handle(new GetCustomerByIdQuery(c.getCustomerIdValue()))
                        .map(customer -> customer.isOwnedBy(currentUser.organizationId()) || customer.isLinkedTo(currentUser.organizationId()))
                        .orElse(false));
    }
}
