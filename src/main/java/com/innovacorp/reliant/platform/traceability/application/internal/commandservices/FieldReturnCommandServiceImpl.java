package com.innovacorp.reliant.platform.traceability.application.internal.commandservices;

import com.innovacorp.reliant.platform.traceability.application.commandservices.FieldReturnCommandService;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.FieldReturn;
import com.innovacorp.reliant.platform.traceability.domain.model.aggregates.Recuperation;
import com.innovacorp.reliant.platform.traceability.domain.model.commands.RegisterFieldReturnCommand;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.RecuperationStatus;
import com.innovacorp.reliant.platform.traceability.domain.repositories.CustomerRepository;
import com.innovacorp.reliant.platform.traceability.domain.repositories.FieldReturnRepository;
import com.innovacorp.reliant.platform.traceability.domain.repositories.RecoveredComponentRepository;
import com.innovacorp.reliant.platform.traceability.domain.repositories.RecuperationRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Registers field returns (US40). The origin of the return is the latest COMPLETED recuperation of the component: its
 * hourmeter at entry is the delivery baseline and its linked sessions are the coating evidence (US43).
 */
@Service
public class FieldReturnCommandServiceImpl implements FieldReturnCommandService {
    private final FieldReturnRepository fieldReturnRepository;
    private final RecoveredComponentRepository componentRepository;
    private final CustomerRepository customerRepository;
    private final RecuperationRepository recuperationRepository;
    private final CurrentUserProvider currentUserProvider;

    public FieldReturnCommandServiceImpl(FieldReturnRepository fieldReturnRepository, RecoveredComponentRepository componentRepository,
                                         CustomerRepository customerRepository, RecuperationRepository recuperationRepository, CurrentUserProvider currentUserProvider) {
        this.fieldReturnRepository = fieldReturnRepository;
        this.componentRepository = componentRepository;
        this.customerRepository = customerRepository;
        this.recuperationRepository = recuperationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public Result<FieldReturn, ApplicationError> handle(RegisterFieldReturnCommand command) {
        var currentUser = currentUserProvider.current();
        var component = componentRepository.findById(command.componentId());
        if (component.isEmpty()) {
            return Result.failure(ApplicationError.notFound("component", String.valueOf(command.componentId())));
        }
        var customer = customerRepository.findById(component.get().getCustomerIdValue());
        if (customer.isEmpty() || !(customer.get().isOwnedBy(currentUser.organizationId()) || customer.get().isLinkedTo(currentUser.organizationId()))) {
            return Result.failure(ApplicationError.notFound("component", String.valueOf(command.componentId())));
        }
        var origin = recuperationRepository.findAllByCustomerId(new CustomerId(customer.get().getId())).stream()
                .filter(r -> r.getComponentIdValue().equals(component.get().getId()) && r.getStatus() == RecuperationStatus.COMPLETED)
                .max(Comparator.comparing(Recuperation::getCompletedAt, Comparator.nullsFirst(Comparator.naturalOrder())));
        if (origin.isEmpty()) {
            return Result.failure(ApplicationError.businessRuleViolation("component-status", "The component has no completed recuperation to return from"));
        }
        try {
            var fieldReturn = new FieldReturn(null, new ComponentId(component.get().getId()), new CustomerId(customer.get().getId()), origin.get().getId(),
                    new OrganizationId(customer.get().getSupplierOrganizationIdValue()), customer.get().getLinkedAssetOwnerOrganizationId(),
                    new OrganizationId(currentUser.organizationId()), command.returnedAt(), origin.get().getHourmeterAtEntry(), command.hourmeterAtReturn(),
                    component.get().getPcrTargetHours(), command.reason(), List.copyOf(origin.get().getLinkedSessionIds()));
            component.get().markReturned();
            componentRepository.save(component.get());
            return Result.success(fieldReturnRepository.save(fieldReturn));
        } catch (IllegalArgumentException e) {
            return Result.failure(ApplicationError.validationError("FieldReturn", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Field return registration", e.getMessage()));
        }
    }
}
