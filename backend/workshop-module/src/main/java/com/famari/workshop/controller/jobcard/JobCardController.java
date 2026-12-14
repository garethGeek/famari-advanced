package com.famari.workshop.controller.jobcard;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.jobcard.JobCardCompleteRequestDto;
import com.famari.workshop.dto.jobcard.JobCardDefaultsDto;
import com.famari.workshop.dto.jobcard.JobCardHoldRequestDto;
import com.famari.workshop.dto.jobcard.JobCardRequestDto;
import com.famari.workshop.dto.jobcard.JobCardResponseDto;
import com.famari.workshop.enums.jobcard.JobCardPriority;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import com.famari.workshop.service.jobcard.JobCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Workshop job cards (PHP JobCardController, routes job-cards.*).
 */
@Tag(name = "Workshop - Job Cards")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/job-cards")
public class JobCardController {

    private final JobCardService jobCardService;

    @Operation(summary = "Search job cards (paged; filters replace PHP filter-by-status / filter-by-vehicle)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<JobCardResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) JobCardStatus status,
            @RequestParam(required = false) JobCardPriority priority,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(jobCardService.search(search, status, priority, vehicleId, assignedToId,
                PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Job cards for dropdowns; openOnly=true keeps those that accept requisitions")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(@RequestParam(defaultValue = "false") boolean openOnly) {
        return ListResponse.success(jobCardService.lookup(openOnly));
    }

    @Operation(summary = "Pre-filled values for a job card raised from a maintenance request")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @GetMapping("/defaults")
    public Response<JobCardDefaultsDto> defaults(@RequestParam Long maintenanceRequestId) {
        return Response.success(jobCardService.defaultsFromMaintenanceRequest(maintenanceRequestId));
    }

    @Operation(summary = "One job card with its requisitions and available actions")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<JobCardResponseDto> get(@PathVariable Long id) {
        return Response.success(jobCardService.getById(id));
    }

    @Operation(summary = "Create a job card (number JCyyyyMMdd####, status CREATED)")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<JobCardResponseDto> create(@Valid @RequestBody JobCardRequestDto request) {
        JobCardResponseDto created = jobCardService.create(request);
        return Response.success(created, "Job card created successfully with number: " + created.getJobCardNumber());
    }

    @Operation(summary = "Update a created or on-hold job card")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PutMapping("/{id}")
    public Response<JobCardResponseDto> update(@PathVariable Long id, @Valid @RequestBody JobCardRequestDto request) {
        return Response.success(jobCardService.update(id, request), "Job card updated successfully.");
    }

    @Operation(summary = "Delete a created job card that has no requisitions")
    @RequiredPermission(PermissionCode.WORKSHOP_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        jobCardService.delete(id);
        return Response.success("Job card deleted successfully.");
    }

    @Operation(summary = "Start (or resume) work; all requisitions must be approved")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PatchMapping("/{id}/mark-in-progress")
    public Response<JobCardResponseDto> markInProgress(@PathVariable Long id) {
        return Response.success(jobCardService.markInProgress(id), "Job card marked as in progress.");
    }

    @Operation(summary = "Put a job card on hold (optional reason is appended to the notes)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PatchMapping("/{id}/mark-on-hold")
    public Response<JobCardResponseDto> markOnHold(@PathVariable Long id,
                                                   @Valid @RequestBody(required = false) JobCardHoldRequestDto request) {
        return Response.success(jobCardService.markOnHold(id, request == null ? null : request.getReason()),
                "Job card marked as on hold.");
    }

    @Operation(summary = "Complete an in-progress job card; its open requisitions are completed too")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PatchMapping("/{id}/mark-completed")
    public Response<JobCardResponseDto> markCompleted(@PathVariable Long id,
                                                      @Valid @RequestBody JobCardCompleteRequestDto request) {
        return Response.success(jobCardService.markCompleted(id, request), "Job card marked as completed successfully.");
    }
}
