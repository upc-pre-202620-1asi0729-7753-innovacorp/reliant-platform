package com.innovacorp.reliant.platform.traceability.interfaces.acl;

/**
 * ACL facade that exposes Traceability capabilities to other bounded contexts. Primitives only, queries only:
 * facts that change Traceability (a session started for a recuperation) arrive as integration events.
 */
public interface TraceabilityContextFacade {
    /** @return the supplier organization id of the recuperation, or 0L when it does not exist. */
    Long fetchRecuperationSupplierOrganizationId(Long recuperationId);

    /** @return the component type of the recuperation's component (e.g. ROD), or an empty string when the recuperation does not exist. */
    String fetchRecuperationComponentType(Long recuperationId);
}