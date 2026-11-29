package com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.ComponentId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.CustomerId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.PcrOutcome;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.converters.ComponentIdPersistenceConverter;
import com.innovacorp.reliant.platform.traceability.infrastructure.persistence.jpa.converters.CustomerIdPersistenceConverter;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.converters.OrganizationIdPersistenceConverter;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "field_returns", indexes = {
        @Index(name = "ix_field_return_component", columnList = "component_id"),
        @Index(name = "ix_field_return_supplier", columnList = "supplier_organization_id"),
        @Index(name = "ix_field_return_asset_owner", columnList = "asset_owner_organization_id")
})
@Getter
@Setter
@NoArgsConstructor
public class FieldReturnPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Convert(converter = ComponentIdPersistenceConverter.class)
    @Column(name = "component_id", nullable = false)
    private ComponentId componentId;

    @Convert(converter = CustomerIdPersistenceConverter.class)
    @Column(name = "customer_id", nullable = false)
    private CustomerId customerId;

    @Column(name = "recuperation_id")
    private Long recuperationId;

    @Convert(converter = OrganizationIdPersistenceConverter.class)
    @Column(name = "supplier_organization_id", nullable = false)
    private OrganizationId supplierOrganizationId;

    @Column(name = "asset_owner_organization_id")
    private Long assetOwnerOrganizationId;

    @Convert(converter = OrganizationIdPersistenceConverter.class)
    @Column(name = "registered_by_organization_id", nullable = false)
    private OrganizationId registeredByOrganizationId;

    @Column(name = "returned_at", nullable = false)
    private LocalDate returnedAt;

    @Column(name = "hourmeter_at_delivery")
    private Integer hourmeterAtDelivery;

    @Column(name = "hourmeter_at_return", nullable = false)
    private Integer hourmeterAtReturn;

    @Column(name = "pcr_target_hours")
    private Integer pcrTargetHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "pcr_outcome", nullable = false, length = 20)
    private PcrOutcome pcrOutcome;

    @Column(name = "reason", nullable = false, length = 300)
    private String reason;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "field_return_origin_sessions", joinColumns = @JoinColumn(name = "field_return_id"))
    @Column(name = "spray_session_id", nullable = false)
    private List<Long> originSpraySessionIds = new ArrayList<>();
}
