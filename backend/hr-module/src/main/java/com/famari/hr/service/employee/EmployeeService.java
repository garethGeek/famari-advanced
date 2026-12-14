package com.famari.hr.service.employee;

import com.famari.common.dto.LookupDto;
import com.famari.hr.dto.employee.EmployeeAttendanceSummaryDto;
import com.famari.hr.dto.employee.EmployeeRequestDto;
import com.famari.hr.dto.employee.EmployeeResponseDto;
import com.famari.hr.dto.employee.EmployeeStatsDto;
import com.famari.hr.dto.employee.NextEmployeeNumberDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeService {

    /** PHP HRController::employees: search, department and status (active / inactive) filters. */
    Page<EmployeeResponseDto> search(String search, String department, String status, Pageable pageable);

    EmployeeStatsDto stats();

    List<LookupDto> lookup(String department, Boolean activeOnly);

    List<String> departments();

    NextEmployeeNumberDto nextEmployeeNumber();

    EmployeeResponseDto getById(Long id);

    EmployeeResponseDto create(EmployeeRequestDto request);

    EmployeeResponseDto update(Long id, EmployeeRequestDto request);

    void delete(Long id);

    /** PHP Employee::getAttendanceSummary. Defaults: current month up to today. */
    EmployeeAttendanceSummaryDto attendanceSummary(Long id, LocalDate startDate, LocalDate endDate);
}
