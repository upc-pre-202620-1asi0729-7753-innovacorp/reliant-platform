package com.innovacorp.reliant.platform.notifications.application.internal.commandservices;

import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.acl.ExternalIamService;
import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.email.EmailAlertSender;
import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.EmailDeliveryStatus;
import com.innovacorp.reliant.platform.notifications.domain.repositories.AlertRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertCommandServiceImplTest {

    @Mock
    private AlertRepository alertRepository;
    @Mock
    private ExternalIamService externalIamService;
    @Mock
    private EmailAlertSender emailAlertSender;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private final RaiseAlertCommand command = new RaiseAlertCommand(1L, "PARAMETER_DEVIATION", "WARNING", "Warning band: oxygen_flow", "oxygen_flow = 465 lpm",
            1L, 5L, null, "oxygen_flow", 465.0, "deviation:5:oxygen_flow:WARNING");

    @Test
    void aPendingAlertWithTheSameKeyIsNotRaisedAgain() {
        when(alertRepository.existsPendingByDedupeKey(new OrganizationId(1L), "deviation:5:oxygen_flow:WARNING")).thenReturn(true);
        var service = new AlertCommandServiceImpl(alertRepository, externalIamService, emailAlertSender, currentUserProvider);

        assertTrue(service.handle(command).isEmpty());
        verify(alertRepository, never()).save(any());
    }

    @Test
    void aFailedEmailIsRecordedAndTheAlertStaysAvailable() {
        when(alertRepository.existsPendingByDedupeKey(any(), anyString())).thenReturn(false);
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(externalIamService.fetchEmailAlertRecipients(1L, "WARNING")).thenReturn(List.of("jsalinas@fesa.com.pe"));
        when(emailAlertSender.send(anyList(), anyString(), anyString())).thenReturn(false);
        var service = new AlertCommandServiceImpl(alertRepository, externalIamService, emailAlertSender, currentUserProvider);

        var alert = service.handle(command).orElseThrow();

        assertEquals(EmailDeliveryStatus.FAILED, alert.getEmailDeliveryStatus());
        assertEquals(1, alert.getEmailRecipients());
        verify(alertRepository, times(2)).save(any(Alert.class));
    }
}
