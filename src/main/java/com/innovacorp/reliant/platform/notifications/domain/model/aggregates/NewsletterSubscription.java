package com.innovacorp.reliant.platform.notifications.domain.model.aggregates;

import com.innovacorp.reliant.platform.notifications.domain.model.valueobjects.NewsletterSubscriptionStatus;
import com.innovacorp.reliant.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.util.Objects;
import java.util.regex.Pattern;

/** A visitor's request to receive the InnovaCorp newsletter (US49), registered in the Mailchimp audience (TS18). */
@Getter
public class NewsletterSubscription extends AbstractDomainAggregateRoot<NewsletterSubscription> {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Long id;
    private final String email;
    private final String source;
    private NewsletterSubscriptionStatus status;
    private String providerMemberId;
    private String failureReason;

    public NewsletterSubscription(Long id, String email, String source, NewsletterSubscriptionStatus status, String providerMemberId, String failureReason) {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) throw new IllegalArgumentException("validation.newsletter.email.invalid");
        this.id = id;
        this.email = email.trim().toLowerCase();
        this.source = source == null || source.isBlank() ? "landing-page" : source.trim();
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.providerMemberId = providerMemberId;
        this.failureReason = failureReason;
    }

    public static NewsletterSubscription requested(String email, String source) {
        return new NewsletterSubscription(null, email, source, NewsletterSubscriptionStatus.FAILED, null, null);
    }

    public static NewsletterSubscription reconstitute(Long id, String email, String source, NewsletterSubscriptionStatus status, String providerMemberId, String failureReason) {
        return new NewsletterSubscription(id, email, source, status, providerMemberId, failureReason);
    }

    public void markSubscribed(String providerMemberId) {
        this.status = NewsletterSubscriptionStatus.SUBSCRIBED;
        this.providerMemberId = providerMemberId;
        this.failureReason = null;
    }

    public void markAlreadySubscribed() {
        this.status = NewsletterSubscriptionStatus.ALREADY_SUBSCRIBED;
        this.failureReason = null;
    }

    public void markFailed(String reason) {
        this.status = NewsletterSubscriptionStatus.FAILED;
        this.failureReason = reason;
    }
}
