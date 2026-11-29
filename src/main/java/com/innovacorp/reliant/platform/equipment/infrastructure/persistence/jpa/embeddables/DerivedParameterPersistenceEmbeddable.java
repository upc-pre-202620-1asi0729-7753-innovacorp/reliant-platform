package com.innovacorp.reliant.platform.equipment.infrastructure.persistence.jpa.embeddables;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persistence representation of DerivedParameter (element collection row).
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DerivedParameterPersistenceEmbeddable {

    @Column(name = "name", nullable = false, length = 60)
    private String name;

    @Column(name = "left_parameter", nullable = false, length = 60)
    private String leftParameter;

    @Column(name = "operator", nullable = false, length = 1)
    private String operator;

    @Column(name = "right_parameter", nullable = false, length = 60)
    private String rightParameter;

    @Column(name = "unit_symbol", length = 20)
    private String unitSymbol;
}
