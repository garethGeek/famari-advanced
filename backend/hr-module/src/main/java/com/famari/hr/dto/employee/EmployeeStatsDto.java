package com.famari.hr.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Employee list summary cards and department breakdown (PHP HRController::employees). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeStatsDto {

    private long totalEmployees;
    private long activeEmployees;
    private long inactiveEmployees;
    private List<DepartmentCountDto> departmentStats;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentCountDto {
        private String department;
        private long count;
    }
}
