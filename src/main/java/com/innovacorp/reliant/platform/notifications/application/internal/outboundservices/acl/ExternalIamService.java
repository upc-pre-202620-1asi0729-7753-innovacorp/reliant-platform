package com.innovacorp.reliant.platform.notifications.application.internal.outboundservices.acl;

import com.innovacorp.reliant.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;

/** ACL service used by Notifications to ask IAM who wants alerts by e-mail (US33, US51). */
@Service("notificationsExternalIamService")
public class ExternalIamService {
    private final IamContextFacade iamContextFacade;

    public ExternalIamService(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    public List<String> fetchEmailAlertRecipients(Long organizationId, String severity) {
        return iamContextFacade.fetchEmailAlertRecipients(organizationId, severity);
    }
}
