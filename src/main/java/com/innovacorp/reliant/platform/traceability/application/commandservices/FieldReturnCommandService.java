package com.innovacorp.reliant.platform.traceability.application.commandservices;

import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.commands.RegisterFieldReturnCommand;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

public interface FieldReturnCommandService {
    Result<FieldReturn, ApplicationError> handle(RegisterFieldReturnCommand command);
}
