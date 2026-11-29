package com.innovacorp.reliant.platform.equipment.infrastructure.persistence.jpa.entities;

import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagMappingStatus;
import com.innovacorp.reliant.platform.equipment.domain.model.valueobjects.TagRole;
import com.innovacorp.reliant.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "controller_tags", uniqueConstraints = @UniqueConstraint(name = "uk_controller_tag_name", columnNames = {"controller_id", "tag_name"}))
@Getter
@Setter
@NoArgsConstructor
public class ControllerTagPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "controller_id", nullable = false)
    private ControllerPersistenceEntity controller;

    @Column(name = "tag_name", nullable = false, length = 120)
    private String tagName;

    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType;

    @Column(name = "description", length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TagMappingStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private TagRole role;

    @Column(name = "subsystem_id")
    private Long subsystemId;

    @Column(name = "parameter", length = 60)
    private String parameter;

    @Column(name = "unit_symbol", length = 20)
    private String unitSymbol;

    @Column(name = "confirmed_by_user_id")
    private Long confirmedByUserId;
}
