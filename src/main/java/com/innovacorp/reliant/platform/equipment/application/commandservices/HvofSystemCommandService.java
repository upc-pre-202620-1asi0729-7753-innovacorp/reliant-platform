package com.innovacorp.reliant.platform.equipment.application.commandservices;

import com.innovacorp.reliant.platform.equipment.domain.model.aggregates.HvofSystem;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.ChangeHvofSystemStatusCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.ConfirmTagMappingCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.ImportControllerTagsCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.RegisterControllerCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.RegisterHvofSubsystemCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.commands.RegisterHvofSystemCommand;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.Controller;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.ControllerTag;
import com.innovacorp.reliant.platform.equipment.domain.model.entities.HvofSubsystem;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

import java.util.List;

public interface HvofSystemCommandService {
    Result<HvofSystem, ApplicationError> handle(RegisterHvofSystemCommand command);

    Result<HvofSubsystem, ApplicationError> handle(RegisterHvofSubsystemCommand command);

    Result<Controller, ApplicationError> handle(RegisterControllerCommand command);

    Result<List<ControllerTag>, ApplicationError> handle(ImportControllerTagsCommand command);

    Result<ControllerTag, ApplicationError> handle(ConfirmTagMappingCommand command);

    Result<HvofSystem, ApplicationError> handle(ChangeHvofSystemStatusCommand command);
}