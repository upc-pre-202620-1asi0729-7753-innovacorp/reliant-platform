package com.innovacorp.reliant.platform.notifications.infrastructure.email.mailchimp;

import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.email.EmailAlertSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * E-mail adapter on Mailchimp Transactional (US51). Without an API key the channel is reported as failed and the
 * alert stays in the platform; nothing is thrown either way.
 */
@Service
public class MailchimpTransactionalEmailAlertSender implements EmailAlertSender {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailchimpTransactionalEmailAlertSender.class);
    private static final String SEND_URL = "https://mandrillapp.com/api/1.0/messages/send";

    private final RestClient restClient = RestClient.create();
    private final String apiKey;
    private final String fromEmail;
    private final String fromName;

    public MailchimpTransactionalEmailAlertSender(@Value("${mailchimp.transactional-api-key:}") String apiKey,
                                                  @Value("${mailchimp.from-email:alerts@reliant.innovacorp.pe}") String fromEmail,
                                                  @Value("${mailchimp.from-name:Reliant}") String fromName) {
        this.apiKey = apiKey;
        this.fromEmail = fromEmail;
        this.fromName = fromName;
    }

    @Override
    public boolean send(List<String> recipients, String subject, String body) {
        if (apiKey == null || apiKey.isBlank()) {
            LOGGER.warn("MAILCHIMP_TRANSACTIONAL_API_KEY is not set; e-mail alert '{}' to {} recipient(s) not sent", subject, recipients.size());
            return false;
        }
        try {
            var to = recipients.stream().map(email -> Map.of("email", email, "type", "to")).toList();
            var payload = Map.of(
                    "key", apiKey,
                    "message", Map.of("from_email", fromEmail, "from_name", fromName, "subject", subject, "text", body, "to", to));
            var response = restClient.post().uri(SEND_URL).contentType(MediaType.APPLICATION_JSON).body(payload).retrieve().body(List.class);
            if (response == null) return false;
            boolean allAccepted = response.stream().allMatch(item -> item instanceof Map<?, ?> m
                    && ("sent".equals(m.get("status")) || "queued".equals(m.get("status")) || "scheduled".equals(m.get("status"))));
            if (!allAccepted) LOGGER.warn("Mailchimp Transactional rejected part of '{}': {}", subject, response);
            return allAccepted;
        } catch (Exception e) {
            LOGGER.warn("Mailchimp Transactional unavailable for '{}': {}", subject, e.getMessage());
            return false;
        }
    }
}
