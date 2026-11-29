package com.innovacorp.reliant.platform.iam.interfaces.acl;

import java.util.List;

/**
 * ACL facade that exposes IAM bounded context capabilities to other contexts. Primitives only: no
 * {@code iam.domain} type leaks out, and {@code 0L} / an empty string are the "not found" sentinels, never an
 * exception, because the caller treats a miss as a routine outcome to check.
 */
public interface IamContextFacade {
    /** @return the id of the ASSET_OWNER organization registered with that RUC, or 0L when there is none. */
    Long fetchAssetOwnerOrganizationIdByRuc(String ruc);

    /** @return the legal name of the organization, or an empty string when it does not exist. */
    String fetchOrganizationLegalNameById(Long organizationId);

    /**
     * @return the e-mail addresses of the organization's users who asked to be e-mailed about alerts of that severity
     * (WARNING or CRITICAL), or an empty list. Users who never saved preferences receive no e-mail.
     */
    List<String> fetchEmailAlertRecipients(Long organizationId, String severity);
}
