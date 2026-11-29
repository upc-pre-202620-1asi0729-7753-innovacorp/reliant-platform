package com.innovacorp.reliant.platform.notifications.infrastructure.newsletter.mailchimp;

import com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.newsletter.NewsletterAudienceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

/**
 * Newsletter adapter on the Mailchimp Marketing API (TS18): adds the e-mail to the audience with status "subscribed".
 * Mailchimp answers 400 "Member Exists" for duplicates, which becomes {@code alreadySubscribed}; a missing key or a
 * network failure becomes {@code unavailable} (503 to the caller).
 */
@Service
public class MailchimpAudienceService implements NewsletterAudienceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MailchimpAudienceService.class);

    private final RestClient restClient = RestClient.create();
    private final String apiKey;
    private final String serverPrefix;
    private final String audienceId;

    public MailchimpAudienceService(@Value("${mailchimp.api-key:}") String apiKey,
                                    @Value("${mailchimp.server-prefix:}") String serverPrefix,
                                    @Value("${mailchimp.audience-id:}") String audienceId) {
        this.apiKey = apiKey;
        this.serverPrefix = serverPrefix;
        this.audienceId = audienceId;
    }

    @Override
    public AudienceResult subscribe(String email, String source) {
        if (apiKey == null || apiKey.isBlank() || serverPrefix == null || serverPrefix.isBlank() || audienceId == null || audienceId.isBlank()) {
            return AudienceResult.unavailable("Mailchimp is not configured (MAILCHIMP_API_KEY, MAILCHIMP_SERVER_PREFIX, MAILCHIMP_AUDIENCE_ID)");
        }
        var url = "https://%s.api.mailchimp.com/3.0/lists/%s/members".formatted(serverPrefix, audienceId);
        var payload = Map.of("email_address", email, "status", "subscribed", "tags", java.util.List.of(source));
        try {
            var response = restClient.post().uri(url)
                    .headers(h -> h.setBasicAuth("reliant", apiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);
            var memberId = response == null ? null : String.valueOf(response.get("id"));
            return AudienceResult.subscribed(memberId);
        } catch (RestClientResponseException e) {
            var responseBody = e.getResponseBodyAsString();
            if (e.getStatusCode().value() == 400 && responseBody.contains("Member Exists")) {
                return AudienceResult.alreadySubscribed();
            }
            if (e.getStatusCode().is4xxClientError()) {
                LOGGER.warn("Mailchimp rejected {}: {}", email, responseBody);
                return AudienceResult.rejected("Mailchimp rejected the e-mail address");
            }
            LOGGER.warn("Mailchimp error for {}: {} {}", email, e.getStatusCode(), responseBody);
            return AudienceResult.unavailable("Mailchimp answered " + e.getStatusCode().value());
        } catch (Exception e) {
            LOGGER.warn("Mailchimp unavailable for {}: {}", email, e.getMessage());
            return AudienceResult.unavailable("Mailchimp is unavailable");
        }
    }
}
