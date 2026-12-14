package com.famari.workshop.service.request;

import com.famari.workshop.dto.request.PartRequestDecisionDto;
import com.famari.workshop.dto.request.SparePartRequestResponseDto;

/**
 * Decisions on spare part requests (PHP MaintenanceWorkflowController::approveParts / ::rejectParts).
 */
public interface PartRequestService {

    /**
     * Allocates the parts from stock, or, when stock is short, raises a purchase order and leaves the
     * request ORDERED until the order is received.
     */
    WorkflowResult<SparePartRequestResponseDto> approve(Long partRequestId, PartRequestDecisionDto request);

    SparePartRequestResponseDto reject(Long partRequestId, PartRequestDecisionDto request);
}
