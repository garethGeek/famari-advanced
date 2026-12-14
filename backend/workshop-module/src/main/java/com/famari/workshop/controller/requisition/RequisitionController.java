package com.famari.workshop.controller.requisition;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.workshop.dto.requisition.RequisitionInventoryOptionDto;
import com.famari.workshop.dto.requisition.RequisitionRemarksRequestDto;
import com.famari.workshop.dto.requisition.RequisitionRequestDto;
import com.famari.workshop.dto.requisition.RequisitionResponseDto;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import com.famari.workshop.service.requisition.RequisitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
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
 * Requisition lists of job cards with manager and head approval (PHP RequisitionListController,
 * routes requisitions.*).
 */
@Tag(name = "Workshop - Requisitions")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/workshop/requisitions")
public class RequisitionController {

    private final RequisitionService requisitionService;

    @Operation(summary = "Search requisition lists (paged)")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping
    public PageResponse<RequisitionResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) RequisitionListStatus status,
            @RequestParam(required = false) Long jobCardId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(requisitionService.search(search, status, jobCardId, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Manager approval queue (MANAGER_PENDING, oldest submission first, with items)")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @GetMapping("/manager-queue")
    public PageResponse<RequisitionResponseDto> managerQueue(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        return PageResponse.success(requisitionService.managerQueue(page, size));
    }

    @Operation(summary = "Head approval queue (HEAD_PENDING, oldest manager approval first, with items)")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @GetMapping("/head-queue")
    public PageResponse<RequisitionResponseDto> headQueue(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        return PageResponse.success(requisitionService.headQueue(page, size));
    }

    @Operation(summary = "Active inventory items (with price, category and unit) for the requisition form")
    @RequiredPermission({PermissionCode.WORKSHOP_CREATE, PermissionCode.WORKSHOP_EDIT})
    @GetMapping("/inventory-items")
    public ListResponse<RequisitionInventoryOptionDto> inventoryItems() {
        return ListResponse.success(requisitionService.inventoryOptions());
    }

    @Operation(summary = "One requisition with items and approval progress")
    @RequiredPermission(PermissionCode.WORKSHOP_VIEW)
    @GetMapping("/{id}")
    public Response<RequisitionResponseDto> get(@PathVariable Long id) {
        return Response.success(requisitionService.getById(id));
    }

    @Operation(summary = "Create a draft requisition for an open job card")
    @RequiredPermission(PermissionCode.WORKSHOP_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<RequisitionResponseDto> create(
            @Validated({Default.class, RequisitionRequestDto.OnCreate.class}) @RequestBody RequisitionRequestDto request) {
        return Response.success(requisitionService.create(request), "Requisition list created successfully.");
    }

    @Operation(summary = "Update a draft requisition (items are replaced)")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PutMapping("/{id}")
    public Response<RequisitionResponseDto> update(@PathVariable Long id, @Valid @RequestBody RequisitionRequestDto request) {
        return Response.success(requisitionService.update(id, request), "Requisition updated successfully.");
    }

    @Operation(summary = "Delete a draft requisition")
    @RequiredPermission(PermissionCode.WORKSHOP_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        requisitionService.delete(id);
        return Response.success("Requisition deleted successfully.");
    }

    @Operation(summary = "Submit a draft requisition for manager approval")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PatchMapping("/{id}/submit")
    public Response<RequisitionResponseDto> submit(@PathVariable Long id) {
        return Response.success(requisitionService.submit(id), "Requisition submitted for manager approval.");
    }

    @Operation(summary = "Manager approves (moves to head approval)")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PatchMapping("/{id}/approve-by-manager")
    public Response<RequisitionResponseDto> approveByManager(@PathVariable Long id,
                                                             @Valid @RequestBody(required = false) RequisitionRemarksRequestDto request) {
        return Response.success(requisitionService.approveByManager(id, remarks(request)),
                "Requisition approved by manager. Awaiting head approval.");
    }

    @Operation(summary = "Manager rejects")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PatchMapping("/{id}/reject-by-manager")
    public Response<RequisitionResponseDto> rejectByManager(@PathVariable Long id,
                                                            @Valid @RequestBody(required = false) RequisitionRemarksRequestDto request) {
        return Response.success(requisitionService.rejectByManager(id, remarks(request)), "Requisition rejected by manager.");
    }

    @Operation(summary = "Head approves (final approval; items become approved)")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PatchMapping("/{id}/approve-by-head")
    public Response<RequisitionResponseDto> approveByHead(@PathVariable Long id,
                                                          @Valid @RequestBody(required = false) RequisitionRemarksRequestDto request) {
        return Response.success(requisitionService.approveByHead(id, remarks(request)),
                "Requisition approved successfully. Items are now available for fulfillment.");
    }

    @Operation(summary = "Head rejects")
    @RequiredPermission(PermissionCode.WORKSHOP_APPROVE)
    @PatchMapping("/{id}/reject-by-head")
    public Response<RequisitionResponseDto> rejectByHead(@PathVariable Long id,
                                                         @Valid @RequestBody(required = false) RequisitionRemarksRequestDto request) {
        return Response.success(requisitionService.rejectByHead(id, remarks(request)), "Requisition rejected by head.");
    }

    @Operation(summary = "Mark an approved requisition as completed")
    @RequiredPermission(PermissionCode.WORKSHOP_EDIT)
    @PatchMapping("/{id}/complete")
    public Response<RequisitionResponseDto> complete(@PathVariable Long id) {
        return Response.success(requisitionService.complete(id), "Requisition marked as completed.");
    }

    private static String remarks(RequisitionRemarksRequestDto request) {
        return request == null ? null : request.getRemarks();
    }
}
