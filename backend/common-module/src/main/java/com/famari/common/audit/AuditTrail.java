package com.famari.common.audit;

/**
 * Writes a row to audit_logs (who did what, from which IP). Implemented in the UAA module;
 * every module can inject this interface without depending on the UAA module.
 * Failures to write the audit row are logged and never break the business action (same as PHP).
 */
public interface AuditTrail {

    /**
     * @param action  dotted action name, e.g. "user.created", "requisition.manager_approved"
     * @param details any object; stored as JSON text
     */
    void log(String action, Object details);

    /**
     * @param modelType entity name, e.g. "Vehicle"
     * @param modelId   entity id
     */
    void log(String action, String modelType, Long modelId, Object details);

    /** Same as log(...) with the before/after values of the record. */
    void logChange(String action, String modelType, Long modelId, Object oldValues, Object newValues);
}
