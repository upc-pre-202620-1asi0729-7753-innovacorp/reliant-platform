package com.innovacorp.reliant.platform.iam.application.commandservices;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.commands.UpdateUserPreferencesCommand;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;

public interface UserPreferencesCommandService {
    Result<UserPreferences, ApplicationError> handle(UpdateUserPreferencesCommand command);
}
