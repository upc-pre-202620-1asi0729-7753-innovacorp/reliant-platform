package com.innovacorp.reliant.platform.traceability.domain.model.aggregates;

import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import com.innovacorp.reliant.platform.traceability.domain.model.valueobjects.Ruc;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void linksTheAssetOwnerOrganizationIdempotently() {
        var customer = Customer.reconstitute(5L, new OrganizationId(1L), null, "Sociedad Minera Cerro Verde", new Ruc("20170072465"), "Cerro Verde");

        assertFalse(customer.isLinked());
        customer.linkAssetOwner(9L);
        customer.linkAssetOwner(9L);

        assertTrue(customer.isLinked());
        assertTrue(customer.isLinkedTo(9L));
        assertFalse(customer.isLinkedTo(10L));
    }

    @Test
    void validationGuardsThrowBundleKeysInsteadOfSentences() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> Customer.reconstitute(null, new OrganizationId(1L), null, " ", new Ruc("20170072465"), "Cerro Verde"));

        assertEquals("validation.customer.legal-name.blank", exception.getMessage());
        assertEquals("validation.ruc.format", assertThrows(IllegalArgumentException.class, () -> new Ruc("123")).getMessage());
    }
}
