package com.famari.hr.controller.employee;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.hr.dto.employee.EmployeeAttendanceSummaryDto;
import com.famari.hr.dto.employee.EmployeeRequestDto;
import com.famari.hr.dto.employee.EmployeeResponseDto;
import com.famari.hr.dto.employee.EmployeeStatsDto;
import com.famari.hr.dto.employee.NextEmployeeNumberDto;
import com.famari.hr.service.employee.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Employees (PHP HRController employees / storeEmployee / showEmployee / updateEmployee /
 * destroyEmployee / getNextEmployeeNumber, routes hr.employees.*).
 */
@Tag(name = "HR - Employees")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/hr/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Search employees (name, number, email, department, position); status = active | inactive")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping
    public PageResponse<EmployeeResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return PageResponse.success(employeeService.search(search, department, status, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Employee cards: total, active, inactive and employees per department")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/stats")
    public Response<EmployeeStatsDto> stats() {
        return Response.success(employeeService.stats());
    }

    @Operation(summary = "Employees for dropdowns (name = full name, code = employee number); active only by default")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup(
            @RequestParam(required = false) String department,
            @RequestParam(required = false, defaultValue = "true") Boolean activeOnly) {
        return ListResponse.success(employeeService.lookup(department, activeOnly));
    }

    @Operation(summary = "Departments in use")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/departments")
    public ListResponse<String> departments() {
        return ListResponse.success(employeeService.departments());
    }

    @Operation(summary = "Employee number the next new employee will get (EMP-YYYY-NNNN)")
    @RequiredPermission(PermissionCode.HR_CREATE)
    @GetMapping("/next-number")
    public Response<NextEmployeeNumberDto> nextNumber() {
        return Response.success(employeeService.nextEmployeeNumber());
    }

    @Operation(summary = "One employee")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}")
    public Response<EmployeeResponseDto> get(@PathVariable Long id) {
        return Response.success(employeeService.getById(id));
    }

    @Operation(summary = "Attendance summary of an employee (default: this month up to today)")
    @RequiredPermission(PermissionCode.HR_VIEW)
    @GetMapping("/{id}/attendance-summary")
    public Response<EmployeeAttendanceSummaryDto> attendanceSummary(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Response.success(employeeService.attendanceSummary(id, startDate, endDate));
    }

    @Operation(summary = "Create an employee (the employee number is generated)")
    @RequiredPermission(PermissionCode.HR_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<EmployeeResponseDto> create(@Valid @RequestBody EmployeeRequestDto request) {
        return Response.success(employeeService.create(request), "Employee created successfully.");
    }

    @Operation(summary = "Update an employee")
    @RequiredPermission(PermissionCode.HR_EDIT)
    @PutMapping("/{id}")
    public Response<EmployeeResponseDto> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequestDto request) {
        return Response.success(employeeService.update(id, request), "Employee updated successfully.");
    }

    @Operation(summary = "Delete an employee and its attendance (blocked while it has payroll records)")
    @RequiredPermission(PermissionCode.HR_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return Response.success("Employee deleted successfully.");
    }
}
