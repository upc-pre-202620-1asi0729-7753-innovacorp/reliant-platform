package com.innovacorp.reliant.platform.notifications.application.internal.commandservices;

import com.innovacorp.reliant.platform.notifications.application.commandservices.AlertCommandService;
import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.acl.ExternalIamService;
import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.email.EmailAlertSender;
import com.innovacorp.reliant.platform.notifications.domain.model.aggregates.Alert;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.AttendAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.EscalateOverdueAlertsCommand;
import com.innovacorp.reliant.platform.notifications.domain.model.commands.RaiseAlertCommand;
import com.innovacorp.reliant.platform.notifications.domain.repositories.AlertRepository;
import com.innovacorp.reliant.platform.shared.application.context.CurrentUserProvider;
import com.innovacorp.reliant.platform.shared.application.result.ApplicationError;
import com.innovacorp.reliant.platform.shared.application.result.Result;
import com.innovacorp.reliant.platform.shared.domain.model.valueobjects.OrganizationId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Raises, attends and escalates alerts. The e-mail channel (US51) is tried right after the alert is stored: the users
 * who asked for e-mails of that severity receive it; a provider failure is recorded on the alert and never propagates,
 * so the alert is always available in the platform (US51 scenario 2).
 */
@Service
public class AlertCommandServiceImpl implements AlertCommandService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AlertCommandServiceImpl.class);

    private final AlertRepository alertRepository;
    private final ExternalIamService externalIamService;
    private final EmailAlertSender emailAlertSender;
    private final CurrentUserProvider currentUserProvider;

    public AlertCommandServiceImpl(AlertRepository alertRepository, ExternalIamService externalIamService, EmailAlertSender emailAlertSender,
                                   CurrentUserProvider currentUserProvider) {
        this.alertRepository = alertRepository;
        this.externalIamService = externalIamService;
        this.emailAlertSender = emailAlertSender;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public Optional<Alert> handle(RaiseAlertCommand command) {
        var organizationId = new OrganizationId(command.organizationId());
        if (command.dedupeKey() != null && !command.dedupeKey().isBlank() && alertRepository.existsPendingByDedupeKey(organizationId, command.dedupeKey())) {
            return Optional.empty();
        }
        var alert = alertRepository.save(new Alert(command));
        var recipients = externalIamService.fetchEmailAlertRecipients(command.organizationId(), alert.getSeverity().name());
        if (!recipients.isEmpty()) {
            boolean sent = emailAlertSender.send(recipients, "[Reliant] " + alert.getTitle(), alert.getMessage());
            alert.recordEmailDelivery(sent, recipients.size());
            alert = alertRepository.save(alert);
            if (!sent) LOGGER.warn("E-mail delivery of alert {} failed; the alert stays available in the platform", alert.getId());
        }
        return Optional.of(alert);
    }

    @Override
    @Transactional
    public Result<Alert, ApplicationError> handle(AttendAlertCommand command) {
        var currentUser = currentUserProvider.current();
        var alert = alertRepository.findById(command.alertId()).filter(a -> a.isOwnedBy(currentUser.organizationId()));
        if (alert.isEmpty()) {
            return Result.failure(ApplicationError.notFound("alert", String.valueOf(command.alertId())));
        }
        try {
            alert.get().attend(currentUser.userId());
            return Result.success(alertRepository.save(alert.get()));
        } catch (IllegalStateException e) {
            return Result.failure(ApplicationError.businessRuleViolation("alert-status", e.getMessage()));
        } catch (Exception e) {
            return Result.failure(ApplicationError.unexpected("Alert attention", e.getMessage()));
        }
    }

    @Override
    @Transactional
    public int handle(EscalateOverdueAlertsCommand command) {
        var now = System.currentTimeMillis();
        var olderThanMillis = command.olderThanMinutes() * 60_000L;
        int escalated = 0;
        for (var alert : alertRepository.findAllGeneratedCritical()) {
            if (alert.escalateIfOverdue(olderThanMillis, now)) {
                alertRepository.save(alert);
                var administrators = externalIamService.fetchEmailAlertRecipients(alert.getOrganizationIdValue(), alert.getSeverity().name());
                if (!administrators.isEmpty()) {
                    emailAlertSender.send(administrators, "[Reliant] ESCALATED: " + alert.getTitle(), alert.getMessage());
                }
                escalated++;
            }
        }
        return escalated;
    }
}
