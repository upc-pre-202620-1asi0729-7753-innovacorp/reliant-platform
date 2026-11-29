package com.innovacorp.reliant.platform.iam.domain.repositories;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;

import java.util.List;
import java.util.Optional;

public interface UserPreferencesRepository {
    UserPreferences save(UserPreferences preferences);

    Optional<UserPreferences> findByUserId(Long userId);

    List<UserPreferences> findAllByOrganizationId(OrganizationId organizationId);
}
