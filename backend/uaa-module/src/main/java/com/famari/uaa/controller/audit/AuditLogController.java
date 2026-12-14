package com.famari.uaa.controller.audit;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.uaa.dto.audit.AuditLogResponseDto;
import com.famari.uaa.service.audit.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Audit trail (PHP AccountingController::auditTrail / auditLog).
 */
@Tag(name = "Audit logs")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @Operation(summary = "Search the audit trail (paged)")
    @RequiredPermission(PermissionCode.ADMIN_LOGS_VIEW)
    @GetMapping
    public PageResponse<AuditLogResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "50") int size) {
        return PageResponse.success(auditLogService.search(search, userId, action, from, to,
                PageUtil.of(page, size, "createdAt", "desc")));
    }

    @Operation(summary = "One audit entry")
    @RequiredPermission(PermissionCode.ADMIN_LOGS_VIEW)
    @GetMapping("/{id}")
    public Response<AuditLogResponseDto> get(@PathVariable Long id) {
        return Response.success(auditLogService.getById(id));
    }
}
