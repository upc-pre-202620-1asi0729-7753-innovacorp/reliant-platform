package com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.email;

import java.util.List;

/** Port to the e-mail provider (US51). The infrastructure adapter talks to Mailchimp Transactional. */
public interface EmailAlertSender {
    /** @return true when the provider accepted the message for every recipient. Never throws. */
    boolean send(List<String> recipients, String subject, String body);
}
