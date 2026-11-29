package com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.newsletter;

/** Port to the newsletter audience provider (TS18). The infrastructure adapter talks to the Mailchimp Marketing API. */
public interface NewsletterAudienceService {
    AudienceResult subscribe(String email, String source);

    /** {@code memberId} is set when subscribed; {@code alreadySubscribed} when the provider already had the e-mail; {@code unavailable} when the provider could not be reached or is not configured. */
    record AudienceResult(boolean subscribed, boolean alreadySubscribed, boolean unavailable, String memberId, String detail) {
        public static AudienceResult subscribed(String memberId) { return new AudienceResult(true, false, false, memberId, null); }
        public static AudienceResult alreadySubscribed() { return new AudienceResult(false, true, false, null, null); }
        public static AudienceResult unavailable(String detail) { return new AudienceResult(false, false, true, null, detail); }
        public static AudienceResult rejected(String detail) { return new AudienceResult(false, false, false, null, detail); }
    }
}
