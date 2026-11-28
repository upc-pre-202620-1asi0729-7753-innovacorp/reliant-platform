package com.innovacorp.reliant.platform.traceability.application.internal.eventhandlers;

import com.innovacorp.reliant.platform.processmonitoring.interfaces.events.SpraySessionStartedIntegrationEvent;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.traceability.application.commandservices.RecuperationCommandService;
import com.innovacorp.reliant.platform.traceability.domain.model.commands.LinkSessionToRecuperationCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpraySessionStartedIntegrationEventHandlerTest {

    @Mock
    private RecuperationCommandService recuperationCommandService;

    @Test
    void linksTheStartedSessionToItsRecuperation() {
        when(recuperationCommandService.handle(new LinkSessionToRecuperationCommand(3L, 41L)))
                .thenReturn(Result.failure(ApplicationError.notFound("recuperation", "3")));
        var handler = new SpraySessionStartedIntegrationEventHandler(recuperationCommandService);

        assertDoesNotThrow(() -> handler.on(new SpraySessionStartedIntegrationEvent(41L, 1L, 2L, 3L, 12)));

        verify(recuperationCommandService).handle(new LinkSessionToRecuperationCommand(3L, 41L));
    }
}
