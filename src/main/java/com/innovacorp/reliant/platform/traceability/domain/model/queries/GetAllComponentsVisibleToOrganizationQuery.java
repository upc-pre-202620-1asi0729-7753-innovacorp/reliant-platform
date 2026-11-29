package com.innovacorp.reliant.platform.traceability.domain.model.queries;

/** Every component the organization may see: a supplier's customers' components, or an asset owner's linked customers' components (US39). */
public record GetAllComponentsVisibleToOrganizationQuery(Long organizationId, boolean assetOwner, String serialNumber) {
}
