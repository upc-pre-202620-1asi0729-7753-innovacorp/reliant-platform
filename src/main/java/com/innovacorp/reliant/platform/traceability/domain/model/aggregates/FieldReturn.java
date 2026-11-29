package com.innovacorp.reliant.platform.traceability.domain.model.aggregates;

import com.innovacorp.reliant.platform.traceability.domain.model.events.PrematureFailureDetectedEvent;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrOutcome;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Field return aggregate root: a recovered component came back from the mine (US40). It freezes the facts needed to
 * judge the coating afterwards: the recuperation that produced it, the spray sessions of that recuperation, the hours
 * achieved against the PCR target and the outcome. The asset owner registers it; the supplier is notified when the
 * failure is premature (US43).
 */
@Getter
public class FieldReturn extends AbstractDomainAggregateRoot<FieldReturn> {
    private Long id;
    private final ComponentId componentId;
    private final CustomerId customerId;
    private final Long recuperationId;
    private final OrganizationId supplierOrganizationId;
    private final Long assetOwnerOrganizationId;
    private final OrganizationId registeredByOrganizationId;
    private final LocalDate returnedAt;
    private final Integer hourmeterAtDelivery;
    private final Integer hourmeterAtReturn;
    private final Integer serviceLifeHours;
    private final Integer pcrTargetHours;
    private final PcrOutcome pcrOutcome;
    private final String reason;
    private final List<Long> originSpraySessionIds;

    public FieldReturn(Long id, ComponentId componentId, CustomerId customerId, Long recuperationId, OrganizationId supplierOrganizationId,
                       Long assetOwnerOrganizationId, OrganizationId registeredByOrganizationId, LocalDate returnedAt, Integer hourmeterAtDelivery,
                       Integer hourmeterAtReturn, Integer pcrTargetHours, String reason, List<Long> originSpraySessionIds) {
        if (hourmeterAtReturn == null || hourmeterAtReturn < 0) throw new IllegalArgumentException("validation.field-return.hourmeter.positive");
        if (hourmeterAtDelivery != null && hourmeterAtReturn < hourmeterAtDelivery) throw new IllegalArgumentException("validation.field-return.hourmeter.before-delivery");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("validation.field-return.reason.blank");
        this.id = id;
        this.componentId = Objects.requireNonNull(componentId, "componentId must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.recuperationId = recuperationId;
        this.supplierOrganizationId = Objects.requireNonNull(supplierOrganizationId, "supplierOrganizationId must not be null");
        this.assetOwnerOrganizationId = assetOwnerOrganizationId;
        this.registeredByOrganizationId = Objects.requireNonNull(registeredByOrganizationId, "registeredByOrganizationId must not be null");
        this.returnedAt = returnedAt == null ? LocalDate.now() : returnedAt;
        this.hourmeterAtDelivery = hourmeterAtDelivery;
        this.hourmeterAtReturn = hourmeterAtReturn;
        this.serviceLifeHours = hourmeterAtDelivery == null ? null : hourmeterAtReturn - hourmeterAtDelivery;
        this.pcrTargetHours = pcrTargetHours;
        this.pcrOutcome = PcrOutcome.evaluate(this.serviceLifeHours, pcrTargetHours);
        this.reason = reason.trim();
        this.originSpraySessionIds = new ArrayList<>(originSpraySessionIds == null ? List.of() : originSpraySessionIds);
    }

    public static FieldReturn reconstitute(Long id, ComponentId componentId, CustomerId customerId, Long recuperationId, OrganizationId supplierOrganizationId,
                                           Long assetOwnerOrganizationId, OrganizationId registeredByOrganizationId, LocalDate returnedAt, Integer hourmeterAtDelivery,
                                           Integer hourmeterAtReturn, Integer pcrTargetHours, String reason, List<Long> originSpraySessionIds) {
        return new FieldReturn(id, componentId, customerId, recuperationId, supplierOrganizationId, assetOwnerOrganizationId, registeredByOrganizationId,
                returnedAt, hourmeterAtDelivery, hourmeterAtReturn, pcrTargetHours, reason, originSpraySessionIds);
    }

    public boolean isPrematureFailure() {
        return pcrOutcome == PcrOutcome.PREMATURE_FAILURE;
    }

    public boolean isVisibleTo(Long organizationId) {
        return supplierOrganizationId.organizationId().equals(organizationId) || organizationId.equals(assetOwnerOrganizationId);
    }

    public Long getComponentIdValue() { return componentId.componentId(); }
    public Long getCustomerIdValue() { return customerId.customerId(); }
    public Long getSupplierOrganizationIdValue() { return supplierOrganizationId.organizationId(); }
    public Long getRegisteredByOrganizationIdValue() { return registeredByOrganizationId.organizationId(); }

    /** Called by the repository adapter once the id is known. Never on reconstitution. */
    public void onRegistered() {
        if (isPrematureFailure()) {
            registerDomainEvent(new PrematureFailureDetectedEvent(id, getComponentIdValue(), recuperationId, getSupplierOrganizationIdValue(),
                    assetOwnerOrganizationId, serviceLifeHours, pcrTargetHours, List.copyOf(originSpraySessionIds)));
        }
    }
}
