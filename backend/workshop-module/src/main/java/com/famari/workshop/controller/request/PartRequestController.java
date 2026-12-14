package com.famari.workshop.controller.request;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.workshop.dto.request.PartRequestDecisionDto;
import com.famari.workshop.dto.request.SparePartRequestResponseDto;
import com.famari.workshop.service.request.PartRequestService;
import com.famari.workshop.service.request.WorkflowResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Decisions on spare part requests (PHP MaintenanceWorkflowController::approveParts / ::rejectParts;
 * routes maintenance.parts.approve / .reject).
 */
@Tag(name = "Workshop - Spare Part Requests")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/part-requests")
public class PartRequestController {

    private final PartRequestService partRequestService;

    @Operation(summary = "Approve: allocate from stock, or raise a purchase order when stock is short")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PostMapping("/{id}/approve")
    public Response<SparePartRequestResponseDto> approve(@PathVariable Long id,
                                                         @Valid @RequestBody(required = false) PartRequestDecisionDto request) {
        WorkflowResult<SparePartRequestResponseDto> result = partRequestService.approve(id, request);
        return Response.success(result.data(), result.message());
    }

    @Operation(summary = "Reject a spare part request")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PostMapping("/{id}/reject")
    public Response<SparePartRequestResponseDto> reject(@PathVariable Long id,
                                                        @Valid @RequestBody(required = false) PartRequestDecisionDto request) {
        return Response.success(partRequestService.reject(id, request), "Parts request rejected.");
    }
}
