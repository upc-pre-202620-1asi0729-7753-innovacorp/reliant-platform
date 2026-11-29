package com.innovacorp.reliant.platform.iam.application.internal.queryservices;

import com.innovacorp.reliant.platform.iam.application.queryservices.UserPreferencesQueryService;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetAllUserPreferencesByOrganizationIdQuery;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetUserPreferencesByUserIdQuery;
import com.innovacorp.reliant.platform.iam.domain.repositories.UserPreferencesRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserPreferencesQueryServiceImpl implements UserPreferencesQueryService {
    private final UserPreferencesRepository repository;

    public UserPreferencesQueryServiceImpl(UserPreferencesRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserPreferences> handle(GetUserPreferencesByUserIdQuery query) {
        return repository.findByUserId(query.userId());
    }

    @Override
    public List<UserPreferences> handle(GetAllUserPreferencesByOrganizationIdQuery query) {
        return repository.findAllByOrganizationId(query.organizationId());
    }
}
