package com.innovacorp.reliant.platform.billing.application.internal.commandservices;

import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Plan;
import com.innovacorp.reliant.platform.billing.domain.model.aggregates.Subscription;
import com.innovacorp.reliant.platform.billing.domain.model.commands.CreateSubscriptionCommand;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.PlanType;
import com.innovacorp.reliant.platform.billing.domain.model.valueobjects.SubscriptionStatus;
import com.innovacorp.reliant.platform.billing.domain.repositories.PlanRepository;
import com.innovacorp.reliant.platform.billing.domain.repositories.SubscriptionRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUser;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionCommandServiceImplTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private PlanRepository planRepository;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private final CurrentUser supplierAdmin = new CurrentUser(1L, 1L, "RECUPERATION_SUPPLIER", "cnavarro@fesa.com.pe", Set.of("ROLE_ORG_ADMIN"));
    private final Plan operator = Plan.reconstitute(1L, "Operator", PlanType.OPERATOR, new BigDecimal("70.00"), "PEN", 1, 0);
    private final Plan assetOwner = Plan.reconstitute(2L, "Asset Owner", PlanType.ASSET_OWNER, new BigDecimal("100.00"), "PEN", 0, 200);

    @Test
    void rejectsAPlanOfAnotherSegment() {
        when(currentUserProvider.current()).thenReturn(supplierAdmin);
        when(planRepository.findById(2L)).thenReturn(Optional.of(assetOwner));
        var service = new SubscriptionCommandServiceImpl(subscriptionRepository, planRepository, currentUserProvider);

        var result = service.handle(new CreateSubscriptionCommand(null, 2L, LocalDate.of(2026, 11, 27), LocalDate.of(2027, 11, 27)));

        assertTrue(result instanceof Result.Failure(var error) && error.code().equals("BUSINESS_RULE_VIOLATION"));
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    void cancelsTheActiveSubscriptionBeforeSavingTheNewOne() {
        var active = Subscription.reconstitute(7L, new OrganizationId(1L), 1L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), SubscriptionStatus.ACTIVE);
        when(currentUserProvider.current()).thenReturn(supplierAdmin);
        when(planRepository.findById(1L)).thenReturn(Optional.of(operator));
        when(subscriptionRepository.findActiveByOrganizationId(new OrganizationId(1L))).thenReturn(Optional.of(active));
        when(subscriptionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new SubscriptionCommandServiceImpl(subscriptionRepository, planRepository, currentUserProvider);

        var result = service.handle(new CreateSubscriptionCommand(null, 1L, LocalDate.of(2026, 11, 27), LocalDate.of(2027, 11, 27)));

        assertTrue(result.isSuccess());
        assertEquals(SubscriptionStatus.CANCELLED, active.getStatus());
        verify(subscriptionRepository, times(2)).save(any());
    }
}
