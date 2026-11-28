package com.innovacorp.reliant.platform.faultdiagnosis.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.faultdiagnosis.application.commandservices.FaultRuleCommandService;
import com.innovacorp.reliant.platform.faultdiagnosis.domain.model.commands.SeedDefaultFaultRulesCommand;
import com.innovacorp.reliant.platform.iam.interfaces.events.OrganizationRegisteredIntegrationEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationRegisteredIntegrationEventHandlerTest {

    @Mock
    private FaultRuleCommandService faultRuleCommandService;

    @Test
    void seedsTheDefaultRulesOfANewSupplier() {
        var handler = new OrganizationRegisteredIntegrationEventHandler(faultRuleCommandService);

        handler.on(new OrganizationRegisteredIntegrationEvent(7L, "FESA S.A.", "20100027292", "RECUPERATION_SUPPLIER"));

        verify(faultRuleCommandService).handle(new SeedDefaultFaultRulesCommand(7L));
    }

    @Test
    void ignoresAssetOwners() {
        var handler = new OrganizationRegisteredIntegrationEventHandler(faultRuleCommandService);

        handler.on(new OrganizationRegisteredIntegrationEvent(8L, "Sociedad Minera Cerro Verde", "20170072465", "ASSET_OWNER"));

        verify(faultRuleCommandService, never()).handle(any(SeedDefaultFaultRulesCommand.class));
    }

    @Test
    void neverPropagatesASeedingFailureToTheSignUp() {
        doThrow(new IllegalStateException("database down")).when(faultRuleCommandService).handle(any(SeedDefaultFaultRulesCommand.class));
        var handler = new OrganizationRegisteredIntegrationEventHandler(faultRuleCommandService);

        assertDoesNotThrow(() -> handler.on(new OrganizationRegisteredIntegrationEvent(7L, "FESA S.A.", "20100027292", "RECUPERATION_SUPPLIER")));
    }
}
