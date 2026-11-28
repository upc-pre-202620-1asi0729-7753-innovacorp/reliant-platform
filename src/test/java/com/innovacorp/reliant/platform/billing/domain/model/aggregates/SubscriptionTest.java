package com.innovacorp.reliant.platform.billing.domain.model.aggregates;

import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.events.SubscriptionActivatedEvent;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.SubscriptionStatus;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionTest {

    @Test
    void aNewSubscriptionIsActiveAndRegistersItsEventOnlyWhenAsked() {
        var subscription = new Subscription(new CreateSubscriptionCommand(1L, 1L, LocalDate.of(2026, 11, 27), LocalDate.of(2027, 11, 27)));

        assertTrue(subscription.isActive());
        assertTrue(subscription.domainEvents().isEmpty());
        subscription.onActivated();
        assertInstanceOf(SubscriptionActivatedEvent.class, subscription.domainEvents().iterator().next());
    }

    @Test
    void cancellingTwiceViolatesTheBusinessRule() {
        var subscription = Subscription.reconstitute(5L, new OrganizationId(1L), 1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), SubscriptionStatus.ACTIVE);

        subscription.cancel();

        assertEquals(SubscriptionStatus.CANCELLED, subscription.getStatus());
        assertThrows(IllegalStateException.class, subscription::cancel);
    }

    @Test
    void validationGuardsThrowBundleKeys() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> new Subscription(new CreateSubscriptionCommand(1L, 1L, LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 27))));

        assertEquals("validation.subscription.period.invalid", exception.getMessage());
    }
}
