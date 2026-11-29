package com.innovacorp.reliant.platform.equipment.domain.model.entities;

import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.DeviceType;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.NetworkEndpoint;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.Protocol;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagRole;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
public class Controller {
    private Long id;
    private final int controllerNumber;
    private final DeviceType deviceType;
    private final String serialNumber;
    private final String manufacturer;
    private final String model;
    private final String partNumber;
    private final NetworkEndpoint endpoint;
    private final String endpointUrl;
    private final String tagCatalogId;
    private final List<Protocol> supportedProtocols;
    private final List<ControllerTag> tags = new ArrayList<>();

    public Controller(int controllerNumber, DeviceType deviceType, String serialNumber, String manufacturer, String model, String partNumber,
                      NetworkEndpoint endpoint, String endpointUrl, String tagCatalogId, List<Protocol> supportedProtocols) {
        if (controllerNumber <= 0) throw new IllegalArgumentException("validation.controller.number.positive");
        if (serialNumber == null || serialNumber.isBlank()) throw new IllegalArgumentException("validation.controller.serial-number.blank");
        if (manufacturer == null || manufacturer.isBlank()) throw new IllegalArgumentException("validation.controller.manufacturer.blank");
        if (model == null || model.isBlank()) throw new IllegalArgumentException("validation.controller.model.blank");
        this.controllerNumber = controllerNumber;
        this.deviceType = Objects.requireNonNull(deviceType, "deviceType must not be null");
        this.serialNumber = serialNumber.trim();
        this.manufacturer = manufacturer.trim();
        this.model = model.trim();
        this.partNumber = partNumber == null ? "" : partNumber.trim();
        this.endpoint = Objects.requireNonNull(endpoint, "endpoint must not be null");
        this.endpointUrl = endpointUrl;
        this.tagCatalogId = tagCatalogId;
        this.supportedProtocols = (supportedProtocols == null ? List.<Protocol>of() : supportedProtocols).stream().distinct().toList();
    }

    public static Controller reconstitute(Long id, int controllerNumber, DeviceType deviceType, String serialNumber, String manufacturer, String model,
                                          String partNumber, NetworkEndpoint endpoint, String endpointUrl, String tagCatalogId, List<Protocol> supportedProtocols) {
        var controller = new Controller(controllerNumber, deviceType, serialNumber, manufacturer, model, partNumber, endpoint, endpointUrl, tagCatalogId, supportedProtocols);
        controller.id = id;
        return controller;
    }

    public static Controller reconstitute(Long id, int controllerNumber, DeviceType deviceType, String serialNumber, String manufacturer, String model,
                                          String partNumber, NetworkEndpoint endpoint, String endpointUrl, String tagCatalogId, List<Protocol> supportedProtocols,
                                          List<ControllerTag> tags) {
        var controller = reconstitute(id, controllerNumber, deviceType, serialNumber, manufacturer, model, partNumber, endpoint, endpointUrl, tagCatalogId, supportedProtocols);
        if (tags != null) controller.tags.addAll(tags);
        return controller;
    }

    /**
     * Imports the tag catalog: new tag names are added as DISCOVERED, known names keep their mapping, names missing from
     * the import are kept too (the catalog is a union, so a partial export never loses a confirmed mapping).
     */
    public List<ControllerTag> importTags(List<ControllerTag> imported) {
        if (imported == null || imported.isEmpty()) throw new IllegalArgumentException("validation.controller-tag.catalog.empty");
        for (var tag : imported) {
            if (tags.stream().noneMatch(existing -> existing.getTagName().equalsIgnoreCase(tag.getTagName()))) {
                tags.add(tag);
            }
        }
        return tags;
    }

    public Optional<ControllerTag> tagById(Long tagId) {
        return tags.stream().filter(t -> tagId != null && tagId.equals(t.getId())).findFirst();
    }

    /** Confirms or corrects a tag mapping; two tags of the same controller cannot feed the same process parameter. */
    public ControllerTag confirmMapping(Long tagId, TagRole role, Long subsystemId, String parameter, String unitSymbol, Long confirmedByUserId) {
        var tag = tagById(tagId).orElseThrow(() -> new IllegalArgumentException("validation.controller-tag.not-found"));
        if (role == TagRole.ANALOG_READING && parameter != null
                && tags.stream().anyMatch(other -> other != tag && other.isMapped() && parameter.trim().equals(other.getParameter()))) {
            throw new IllegalStateException("Parameter '" + parameter + "' is already fed by another tag of this controller");
        }
        tag.confirm(role, subsystemId, parameter, unitSymbol, confirmedByUserId);
        return tag;
    }
}