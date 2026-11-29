package com.innovacorp.reliant.platform.iam.application.acl;

import com.innovacorp.reliant.platform.iam.application.queryservices.OrganizationQueryService;
import com.innovacorp.reliant.platform.iam.application.queryservices.UserPreferencesQueryService;
import com.innovacorp.reliant.platform.iam.application.queryservices.UserQueryService;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.User;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.UserPreferences;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetAllUserPreferencesByOrganizationIdQuery;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetUserByIdQuery;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.Organization;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetOrganizationByIdQuery;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetOrganizationByRucQuery;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.Ruc;
import com.innovacorp.reliant.platform.iam.interfaces.acl.IamContextFacade;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Application-layer implementation of the IAM ACL facade. Delegates to iam's own query services and converts their
 * {@code Optional} into the sentinel primitives the facade promises.
 */
@Service
public class IamContextFacadeImpl implements IamContextFacade {
    private final OrganizationQueryService organizationQueryService;
    private final UserQueryService userQueryService;
    private final UserPreferencesQueryService userPreferencesQueryService;

    public IamContextFacadeImpl(OrganizationQueryService organizationQueryService, UserQueryService userQueryService,
                                UserPreferencesQueryService userPreferencesQueryService) {
        this.organizationQueryService = organizationQueryService;
        this.userQueryService = userQueryService;
        this.userPreferencesQueryService = userPreferencesQueryService;
    }

    @Override
    public Long fetchAssetOwnerOrganizationIdByRuc(String ruc) {
        try {
            return organizationQueryService.handle(new GetOrganizationByRucQuery(new Ruc(ruc)))
                    .filter(organization -> !organization.isSupplier())
                    .map(Organization::getId)
                    .orElse(0L);
        } catch (IllegalArgumentException invalidRuc) {
            return 0L;
        }
    }

    @Override
    public String fetchOrganizationLegalNameById(Long organizationId) {
        return organizationQueryService.handle(new GetOrganizationByIdQuery(organizationId))
                .map(Organization::getLegalName)
                .orElse("");
    }

    @Override
    public List<String> fetchEmailAlertRecipients(Long organizationId, String severity) {
        return userPreferencesQueryService.handle(new GetAllUserPreferencesByOrganizationIdQuery(new OrganizationId(organizationId))).stream()
                .filter(preferences -> preferences.wantsEmailFor(severity))
                .map(UserPreferences::getUserId)
                .map(userId -> userQueryService.handle(new GetUserByIdQuery(userId)))
                .flatMap(Optional::stream)
                .map(User::getEmailValue)
                .distinct()
                .toList();
    }
}
