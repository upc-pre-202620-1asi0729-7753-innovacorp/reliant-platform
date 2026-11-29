package com.innovacorp.reliant.platform.traceability.application.acl;

import com.innovacorp.reliant.platform.traceability.application.queryservices.CustomerQueryService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.RecoveredComponentQueryService;
import com.innovacorp.reliant.platform.traceability.application.queryservices.RecuperationQueryService;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.Recuperation;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllCustomersByLinkedAssetOwnerOrganizationIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllRecuperationsByCustomerIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetComponentByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetRecuperationByIdQuery;
import com.innovacorp.reliant.platform.traceability.interfaces.acl.TraceabilityContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application-layer implementation of the Traceability ACL facade.
 */
@Service
public class TraceabilityContextFacadeImpl implements TraceabilityContextFacade {
    private final RecuperationQueryService recuperationQueryService;
    private final RecoveredComponentQueryService componentQueryService;
    private final CustomerQueryService customerQueryService;

    public TraceabilityContextFacadeImpl(RecuperationQueryService recuperationQueryService, RecoveredComponentQueryService componentQueryService,
                                         CustomerQueryService customerQueryService) {
        this.recuperationQueryService = recuperationQueryService;
        this.componentQueryService = componentQueryService;
        this.customerQueryService = customerQueryService;
    }

    @Override
    public Long fetchRecuperationSupplierOrganizationId(Long recuperationId) {
        return recuperationQueryService.handle(new GetRecuperationByIdQuery(recuperationId))
                .map(Recuperation::getSupplierOrganizationIdValue)
                .orElse(0L);
    }

    @Override
    public String fetchRecuperationComponentType(Long recuperationId) {
        return recuperationQueryService.handle(new GetRecuperationByIdQuery(recuperationId))
                .flatMap(recuperation -> componentQueryService.handle(new GetComponentByIdQuery(recuperation.getComponentIdValue())))
                .map(component -> component.getComponentType().name())
                .orElse("");
    }

    @Override
    public List<Long> fetchRecuperationIdsVisibleToAssetOwner(Long assetOwnerOrganizationId, Long componentId) {
        return visibleRecuperations(assetOwnerOrganizationId, componentId).map(Recuperation::getId).toList();
    }

    @Override
    public List<Long> fetchSpraySessionIdsVisibleToAssetOwner(Long assetOwnerOrganizationId, Long componentId) {
        return visibleRecuperations(assetOwnerOrganizationId, componentId).flatMap(r -> r.getLinkedSessionIds().stream()).distinct().toList();
    }

    private java.util.stream.Stream<Recuperation> visibleRecuperations(Long assetOwnerOrganizationId, Long componentId) {
        return customerQueryService.handle(new GetAllCustomersByLinkedAssetOwnerOrganizationIdQuery(assetOwnerOrganizationId)).stream()
                .flatMap(customer -> recuperationQueryService.handle(new GetAllRecuperationsByCustomerIdQuery(new CustomerId(customer.getId()))).stream())
                .filter(r -> componentId == null || componentId.equals(r.getComponentIdValue()));
    }
}
