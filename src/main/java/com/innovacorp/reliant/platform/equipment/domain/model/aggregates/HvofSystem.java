package com.innovacorp.reliant.platform.equipment.domain.model.aggregates;

import com.innovacorp.reliant.platform.equipment.domain.model.commands.RegisterHvofSystemCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.Controller;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.ControllerTag;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.HvofSubsystem;
import com.innovacorp.reliant.platform.equipment.domain.model.events.HvofSystemRegisteredEvent;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.*;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
public class HvofSystem extends AbstractDomainAggregateRoot<HvofSystem> {

    private Long id;
    private final OrganizationId organizationId;
    private final HvofSystemCode code;
    private final String serialNumber;
    private final String systemManufacturer;
    private final String systemModel;
    private final FuelType fuelType;
    private HvofSystemStatus status;
    private final List<HvofSubsystem> subsystems;
    private final List<Controller> controllers;

    public HvofSystem(Long id, OrganizationId organizationId, HvofSystemCode code, String serialNumber,
                      String systemManufacturer, String systemModel, FuelType fuelType, HvofSystemStatus status,
                      List<HvofSubsystem> subsystems, List<Controller> controllers) {
        this.id = id;
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId must not be null");
        this.code = Objects.requireNonNull(code, "code must not be null");
        this.serialNumber = requireText(serialNumber, "validation.hvof-system.serial-number.blank");
        this.systemManufacturer = requireText(systemManufacturer, "validation.hvof-system.manufacturer.blank");
        this.systemModel = requireText(systemModel, "validation.hvof-system.model.blank");
        this.fuelType = Objects.requireNonNull(fuelType, "fuelType must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.subsystems = new ArrayList<>(subsystems == null ? List.of() : subsystems);
        this.controllers = new ArrayList<>(controllers == null ? List.of() : controllers);
    }

    public HvofSystem(OrganizationId organizationId, HvofSystemCode code, String serialNumber,
                      String systemManufacturer, String systemModel, FuelType fuelType) {
        this(null, organizationId, code, serialNumber, systemManufacturer, systemModel,
                fuelType, HvofSystemStatus.ACTIVE, List.of(), List.of());
    }

    public HvofSystem(RegisterHvofSystemCommand command) {
        this(new OrganizationId(command.organizationId()), new HvofSystemCode(command.code()),
                command.serialNumber(), command.systemManufacturer(), command.systemModel(),
                FuelType.fromString(command.fuelType()));
    }

    public static HvofSystem reconstitute(Long id, OrganizationId organizationId, HvofSystemCode code,
                                          String serialNumber, String systemManufacturer, String systemModel,
                                          FuelType fuelType, HvofSystemStatus status,
                                          List<HvofSubsystem> subsystems, List<Controller> controllers) {
        return new HvofSystem(id, organizationId, code, serialNumber, systemManufacturer,
                systemModel, fuelType, status, subsystems, controllers);
    }

    public HvofSubsystem addSubsystem(SubsystemType type, String name, String alias, List<String> parameters) {
        if (subsystems.stream().anyMatch(s -> s.getName().equalsIgnoreCase(name.trim()))) {
            throw new IllegalStateException("A subsystem named '" + name + "' already exists in this system");
        }
        var subsystem = new HvofSubsystem(type, name, alias, parameters);
        subsystems.add(subsystem);
        return subsystem;
    }

    public Controller addController(int controllerNumber, DeviceType deviceType, String serialNumber,
                                    String manufacturer, String model, String partNumber,
                                    NetworkEndpoint endpoint, String endpointUrl, String tagCatalogId,
                                    List<Protocol> protocols) {
        if (controllers.stream().anyMatch(c -> c.getControllerNumber() == controllerNumber)) {
            throw new IllegalStateException("Controller number " + controllerNumber + " already exists in this system");
        }
        var controller = new Controller(controllerNumber, deviceType, serialNumber, manufacturer,
                model, partNumber, endpoint, endpointUrl, tagCatalogId, protocols);
        controllers.add(controller);
        return controller;
    }

    public Optional<Controller> controllerById(Long controllerId) {
        return controllers.stream().filter(c -> controllerId != null && controllerId.equals(c.getId())).findFirst();
    }

    /**
     * Imports the tag catalog of one of the system's controllers (US10). Each tag whose name contains the alias of one
     * of this system's subsystems (for example {@code FDR.Oxygen_Flow} with a subsystem aliased FDR) is proposed for
     * that subsystem.
     */
    public List<ControllerTag> importControllerTags(Long controllerId, List<ImportedTag> items) {
        var controller = controllerById(controllerId).orElseThrow(() -> new IllegalArgumentException("validation.controller.not-found"));
        var tags = items.stream()
                .map(item -> new ControllerTag(item.tagName(), item.dataType(), item.description(), proposeSubsystemIdFor(item.tagName())))
                .toList();
        return controller.importTags(tags);
    }

    /** Confirms or corrects the mapping of a controller tag (US11). */
    public ControllerTag confirmTagMapping(Long controllerId, Long tagId, TagRole role, Long subsystemId, String parameter, String unitSymbol, Long confirmedByUserId) {
        var controller = controllerById(controllerId).orElseThrow(() -> new IllegalArgumentException("validation.controller.not-found"));
        if (subsystemId != null && subsystems.stream().noneMatch(s -> subsystemId.equals(s.getId()))) {
            throw new IllegalArgumentException("validation.subsystem.not-found");
        }
        return controller.confirmMapping(tagId, role, subsystemId, parameter, unitSymbol, confirmedByUserId);
    }

    private Long proposeSubsystemIdFor(String tagName) {
        if (tagName == null) return null;
        var upper = tagName.toUpperCase();
        return subsystems.stream()
                .filter(s -> s.getAlias() != null && !s.getAlias().isBlank() && upper.contains(s.getAlias().trim().toUpperCase()))
                .map(HvofSubsystem::getId)
                .findFirst()
                .orElse(null);
    }

    /** Raw tag as exported from the controller program. */
    public record ImportedTag(String tagName, String dataType, String description) {
    }

    public Long getOrganizationIdValue() {
        return organizationId.organizationId();
    }

    public String getCodeValue() {
        return code.code();
    }

    public void changeStatus(HvofSystemStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public void onCreated() {
        registerDomainEvent(HvofSystemRegisteredEvent.from(this));
    }

    private static String requireText(String value, String messageKey) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(messageKey);
        }
        return value.trim();
    }
}