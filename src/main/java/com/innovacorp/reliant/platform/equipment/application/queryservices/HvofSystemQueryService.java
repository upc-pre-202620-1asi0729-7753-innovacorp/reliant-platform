package com.innovacorp.reliant.platform.equipment.application.queryservices;

import com.innovacorp.reliant.platform.equipment.domain.model.aggregates.HvofSystem;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.Controller;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.ControllerTag;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.HvofSubsystem;
import com.innovacorp.reliant.platform.equipment.domain.model.queries.GetAllControllerTagsByControllerIdQuery;
import com.innovacorp.reliant.platform.equipment.domain.model.queries.GetAllControllersByHvofSystemIdQuery;
import com.innovacorp.reliant.platform.equipment.domain.model.queries.GetAllHvofSubsystemsByHvofSystemIdQuery;
import com.innovacorp.reliant.platform.equipment.domain.model.queries.GetAllHvofSystemsByOrganizationIdQuery;
import com.innovacorp.reliant.platform.equipment.domain.model.queries.GetHvofSystemByIdQuery;

import java.util.List;
import java.util.Optional;

public interface HvofSystemQueryService {
    Optional<HvofSystem> handle(GetHvofSystemByIdQuery query);

    List<HvofSystem> handle(GetAllHvofSystemsByOrganizationIdQuery query);

    List<HvofSubsystem> handle(GetAllHvofSubsystemsByHvofSystemIdQuery query);

    List<Controller> handle(GetAllControllersByHvofSystemIdQuery query);

    List<ControllerTag> handle(GetAllControllerTagsByControllerIdQuery query);
}