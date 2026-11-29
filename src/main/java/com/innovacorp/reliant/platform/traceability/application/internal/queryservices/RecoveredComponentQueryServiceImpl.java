package com.innovacorp.reliant.platform.traceability.application.internal.queryservices;

import com.innovacorp.reliant.platform.traceability.application.queryservices.RecoveredComponentQueryService;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.RecoveredComponent;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.Customer;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllComponentsByCustomerIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetAllComponentsVisibleToOrganizationQuery;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.repositories.CustomerRepository;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.traceability.domain.model.queries.GetComponentByIdQuery;
import com.innovacorp.reliant.platform.traceability.domain.repositories.RecoveredComponentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RecoveredComponentQueryServiceImpl implements RecoveredComponentQueryService {
    private final RecoveredComponentRepository componentRepository;
    private final CustomerRepository customerRepository;

    public RecoveredComponentQueryServiceImpl(RecoveredComponentRepository componentRepository, CustomerRepository customerRepository) {
        this.componentRepository = componentRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public Optional<RecoveredComponent> handle(GetComponentByIdQuery query) {
        return componentRepository.findById(query.componentId());
    }

    @Override
    public List<RecoveredComponent> handle(GetAllComponentsByCustomerIdQuery query) {
        return componentRepository.findAllByCustomerId(query.customerId());
    }

    @Override
    public List<RecoveredComponent> handle(GetAllComponentsVisibleToOrganizationQuery query) {
        var customers = query.assetOwner()
                ? customerRepository.findAllByLinkedAssetOwnerOrganizationId(query.organizationId())
                : customerRepository.findAllBySupplierOrganizationId(new OrganizationId(query.organizationId()));
        return customers.stream()
                .map(Customer::getId)
                .flatMap(customerId -> componentRepository.findAllByCustomerId(new CustomerId(customerId)).stream())
                .filter(c -> query.serialNumber() == null || query.serialNumber().isBlank() || c.getSerialNumber().equalsIgnoreCase(query.serialNumber().trim()))
                .toList();
    }
}
