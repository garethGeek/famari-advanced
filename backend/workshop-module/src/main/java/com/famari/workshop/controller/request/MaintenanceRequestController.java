package com.famari.workshop.controller.request;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.request.AssignTechnicianRequestDto;
import com.famari.workshop.dto.request.CompleteWorkRequestDto;
import com.famari.workshop.dto.request.DiagnosisRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestResponseDto;
import com.famari.workshop.dto.request.MaintenanceRequestStatsDto;
import com.famari.workshop.dto.request.RequestPartsRequestDto;
import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import com.famari.workshop.service.request.MaintenanceRequestService;
import com.famari.workshop.service.request.WorkflowResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Maintenance requests and their workflow (PHP MaintenanceWorkflowController; routes maintenance.requests.*).
 */
@Tag(name = "Workshop - Maintenance Requests")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/maintenance-requests")
public class MaintenanceRequestController {

    private final MaintenanceRequestService requestService;

    @Operation(summary = "Search maintenance requests (paged; default: most urgent, then newest)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<MaintenanceRequestResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) MaintenanceRequestStatus status,
            @RequestParam(required = false) MaintenanceRequestPriority priority,
            @RequestParam(required = false) MaintenanceRequestMaintenanceType maintenanceType,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "priority") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(requestService.search(search, status, priority, maintenanceType, vehicleId,
                assignedToId, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Statistic cards: pending, in progress, completed, parts pending")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/stats")
    public Response<MaintenanceRequestStatsDto> stats() {
        return Response.success(requestService.stats());
    }

    @Operation(summary = "Maintenance requests for dropdowns (optional status / vehicle filter)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(required = false) MaintenanceRequestStatus status,
                                          @RequestParam(required = false) Long vehicleId) {
        return ListResponse.success(requestService.lookup(status, vehicleId));
    }

    @Operation(summary = "Employees who can be assigned (maintenance department, technicians, mechanics)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/technicians")
    public ListResponse<LookupDto> technicians() {
        return ListResponse.success(requestService.technicians());
    }

    @Operation(summary = "One maintenance request with its spare part requests and purchase orders")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<MaintenanceRequestResponseDto> get(@PathVariable Long id) {
        return Response.success(requestService.getById(id));
    }

    @Operation(summary = "Create a maintenance request (status pending)")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<MaintenanceRequestResponseDto> create(@Valid @RequestBody MaintenanceRequestRequestDto request) {
        return Response.success(requestService.create(request), "Maintenance request created successfully.");
    }

    @Operation(summary = "Assign a technician (status inspecting) and send them an SMS")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/assign-technician")
    public Response<MaintenanceRequestResponseDto> assignTechnician(@PathVariable Long id,
                                                                    @Valid @RequestBody AssignTechnicianRequestDto request) {
        WorkflowResult<MaintenanceRequestResponseDto> result = requestService.assignTechnician(id, request);
        return Response.success(result.data(), result.message());
    }

    @Operation(summary = "Save the technician's diagnosis (status in progress)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/diagnosis")
    public Response<MaintenanceRequestResponseDto> diagnosis(@PathVariable Long id,
                                                             @Valid @RequestBody DiagnosisRequestDto request) {
        return Response.success(requestService.updateDiagnosis(id, request), "Diagnosis updated successfully.");
    }

    @Operation(summary = "Request spare parts for the work")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/request-parts")
    public Response<MaintenanceRequestResponseDto> requestParts(@PathVariable Long id,
                                                                @Valid @RequestBody RequestPartsRequestDto request) {
        return Response.success(requestService.requestParts(id, request), "Parts requested successfully.");
    }

    @Operation(summary = "Complete the work and notify supervisors by SMS")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PostMapping("/{id}/complete")
    public Response<MaintenanceRequestResponseDto> complete(@PathVariable Long id,
                                                            @Valid @RequestBody CompleteWorkRequestDto request) {
        WorkflowResult<MaintenanceRequestResponseDto> result = requestService.complete(id, request);
        return Response.success(result.data(), result.message());
    }
}
