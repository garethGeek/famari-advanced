package com.famari.hr.controller.payroll;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.hr.dto.payroll.PayrollPreviewDto;
import com.famari.hr.dto.payroll.PayrollRequestDto;
import com.famari.hr.dto.payroll.PayrollRunDetailDto;
import com.famari.hr.dto.payroll.PayrollRunSummaryDto;
import com.famari.hr.dto.payroll.PayrollStatsDto;
import com.famari.hr.enums.payroll.PayrollStatus;
import com.famari.hr.service.payroll.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Payroll runs (PHP HRController payroll / createPayroll / storePayroll, routes hr.payroll.*;
 * the PHP store action was a placeholder, the logic here is new).
 */
@Tag(name = "HR - Payroll")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/hr/payroll")
public class PayrollController {

    private final PayrollService payrollService;

    @Operation(summary = "Payroll runs, newest first; month/year filter on the pay period start")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping
    public PageResponse<PayrollRunSummaryDto> list(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) PayrollStatus status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size) {
        return PageResponse.success(payrollService.search(month, year, status, page, size));
    }

    @Operation(summary = "Payroll cards: total processed net pay, processed / pending runs, runs this month")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/stats")
    public Response<PayrollStatsDto> stats() {
        return Response.success(payrollService.stats());
    }

    @Operation(summary = "Calculate a payroll run without saving it")
    @RequiredPermission(PermissionCode.HR_CREATE)
    @PostMapping("/preview")
    public Response<PayrollPreviewDto> preview(@Valid @RequestBody PayrollRequestDto request) {
        return Response.success(payrollService.preview(request));
    }

    @Operation(summary = "Create a payroll run (status pending)")
    @RequiredPermission(PermissionCode.HR_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<PayrollRunDetailDto> create(@Valid @RequestBody PayrollRequestDto request) {
        return Response.success(payrollService.create(request), "Payroll created successfully.");
    }

    @Operation(summary = "One payroll run with its employee lines")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{payrollNumber}")
    public Response<PayrollRunDetailDto> get(@PathVariable String payrollNumber) {
        return Response.success(payrollService.get(payrollNumber));
    }

    @Operation(summary = "Process a pending run and generate the payslips")
    @RequiredPermission(PermissionCode.HR_APPROVE)
    @PostMapping("/{payrollNumber}/process")
    public Response<PayrollRunDetailDto> process(@PathVariable String payrollNumber) {
        return Response.success(payrollService.process(payrollNumber), "Payroll processed and payslips generated.");
    }

    @Operation(summary = "Cancel a pending run")
    @RequiredPermission(PermissionCode.HR_APPROVE)
    @PostMapping("/{payrollNumber}/cancel")
    public Response<PayrollRunDetailDto> cancel(@PathVariable String payrollNumber) {
        return Response.success(payrollService.cancel(payrollNumber), "Payroll cancelled.");
    }

    @Operation(summary = "Delete a pending or cancelled run")
    @RequiredPermission(PermissionCode.HR_DELETE)
    @DeleteMapping("/{payrollNumber}")
    public Response<Void> delete(@PathVariable String payrollNumber) {
        payrollService.delete(payrollNumber);
        return Response.success("Payroll deleted successfully.");
    }
}
