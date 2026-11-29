package com.innovacorp.reliant.platform.reporting.application.internal.outboundservices.acl;

import com.innovacorp.reliant.platform.traceability.interfaces.acl.TraceabilityContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;

/** ACL service used by Reporting to know which recuperations and sessions an asset owner may see certificates of (US41). */
@Service("reportingExternalTraceabilityService")
public class ExternalTraceabilityService {
    private final TraceabilityContextFacade traceabilityContextFacade;

    public ExternalTraceabilityService(TraceabilityContextFacade traceabilityContextFacade) {
        this.traceabilityContextFacade = traceabilityContextFacade;
    }

    public List<Long> fetchRecuperationIdsVisibleToAssetOwner(Long assetOwnerOrganizationId, Long componentId) {
        return traceabilityContextFacade.fetchRecuperationIdsVisibleToAssetOwner(assetOwnerOrganizationId, componentId);
    }

    public List<Long> fetchSpraySessionIdsVisibleToAssetOwner(Long assetOwnerOrganizationId, Long componentId) {
        return traceabilityContextFacade.fetchSpraySessionIdsVisibleToAssetOwner(assetOwnerOrganizationId, componentId);
    }
}
