package com.innovacorp.reliant.platform.iam.application.queryservices;

import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetAllUserPreferencesByOrganizationIdQuery;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetUserPreferencesByUserIdQuery;

import java.util.List;
import java.util.Optional;

public interface UserPreferencesQueryService {
    Optional<UserPreferences> handle(GetUserPreferencesByUserIdQuery query);

    List<UserPreferences> handle(GetAllUserPreferencesByOrganizationIdQuery query);
}
