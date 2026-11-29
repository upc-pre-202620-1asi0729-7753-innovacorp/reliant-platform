package com.innovacorp.reliant.platform.iam.application.acl;

import com.innovacorp.reliant.platform.iam.application.queryservices.OrganizationQueryService;
import com.innovacorp.reliant.platform.iam.application.queryservices.UserPreferencesQueryService;
import com.innovacorp.reliant.platform.iam.application.queryservices.UserQueryService;
import com.innovacorp.reliant.platform.iam.domain.model.aggregates.Organization;
import com.innovacorp.reliant.platform.iam.domain.model.queries.GetOrganizationByRucQuery;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.OrganizationStatus;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.OrganizationType;
import com.innovacorp.reliant.platform.iam.domain.model.valueobjects.Ruc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IamContextFacadeImplTest {

    @Mock
    private OrganizationQueryService organizationQueryService;
    @Mock
    private UserQueryService userQueryService;
    @Mock
    private UserPreferencesQueryService userPreferencesQueryService;

    @Test
    void returnsTheAssetOwnerOrganizationIdForItsRuc() {
        var cerroVerde = Organization.reconstitute(9L, "Sociedad Minera Cerro Verde", new Ruc("20170072465"), OrganizationType.ASSET_OWNER, OrganizationStatus.ACTIVE);
        when(organizationQueryService.handle(new GetOrganizationByRucQuery(new Ruc("20170072465")))).thenReturn(Optional.of(cerroVerde));
        var facade = new IamContextFacadeImpl(organizationQueryService, userQueryService, userPreferencesQueryService);

        assertEquals(9L, facade.fetchAssetOwnerOrganizationIdByRuc("20170072465"));
    }

    @Test
    void returnsTheSentinelForSuppliersUnknownRucsAndInvalidRucs() {
        var fesa = Organization.reconstitute(1L, "FESA S.A.", new Ruc("20100027292"), OrganizationType.RECUPERATION_SUPPLIER, OrganizationStatus.ACTIVE);
        when(organizationQueryService.handle(new GetOrganizationByRucQuery(new Ruc("20100027292")))).thenReturn(Optional.of(fesa));
        when(organizationQueryService.handle(new GetOrganizationByRucQuery(new Ruc("20999999999")))).thenReturn(Optional.empty());
        var facade = new IamContextFacadeImpl(organizationQueryService, userQueryService, userPreferencesQueryService);

        assertEquals(0L, facade.fetchAssetOwnerOrganizationIdByRuc("20100027292"));
        assertEquals(0L, facade.fetchAssetOwnerOrganizationIdByRuc("20999999999"));
        assertEquals(0L, facade.fetchAssetOwnerOrganizationIdByRuc("not-a-ruc"));
    }
}
