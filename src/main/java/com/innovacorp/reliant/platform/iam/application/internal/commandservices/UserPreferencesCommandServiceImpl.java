package com.innovacorp.reliant.platform.iam.application.internal.commandservices;

import com.innovacorp.reliant.platform.iam.application.commandservices.UserPreferencesCommandService;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.commands.UpdateUserPreferencesCommand;
import com.innovacorp.reliant.platform.iam.domain.repositories.UserPreferencesRepository;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Upserts the preferences of the authenticated user: the first save creates the row, later saves update it.
 */
@Service
public class UserPreferencesCommandServiceImpl implements UserPreferencesCommandService {
    private final UserPreferencesRepository repository;

    public UserPreferencesCommandServiceImpl(UserPreferencesRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Result<UserPreferences, ApplicationError> handle(UpdateUserPreferencesCommand command) {
        try {
            var preferences = repository.findByUserId(command.userId())
                    .orElseGet(() -> UserPreferences.defaultsFor(command.userId(), new OrganizationId(command.organizationId())));
            preferences.update(command);
            return Result.success(repository.save(preferences));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("UserPreferences", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("User preferences update", e.getMessage()));
        }
    }
}
