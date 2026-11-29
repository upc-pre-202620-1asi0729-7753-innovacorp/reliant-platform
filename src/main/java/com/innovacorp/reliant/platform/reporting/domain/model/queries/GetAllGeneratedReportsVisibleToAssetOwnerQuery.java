package com.innovacorp.reliant.platform.reporting.domain.model.queries;

/** Reports of the suppliers' recuperations and sessions of the asset owner's components (US41). Optional component filter. */
public record GetAllGeneratedReportsVisibleToAssetOwnerQuery(Long assetOwnerOrganizationId, Long componentId) {
}
