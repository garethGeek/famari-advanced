package com.famari.hr.mapper.employee;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.employee.EmployeeResponseDto;
import com.famari.hr.entity.employee.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponseDto toDto(Employee e) {
        return EmployeeResponseDto.builder()
                .id(e.getId())
                .employeeNumber(e.getEmployeeNumber())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .fullName(fullName(e))
                .email(e.getEmail())
                .phone(e.getPhone())
                .department(e.getDepartment())
                .position(e.getPosition())
                .hireDate(e.getHireDate())
                .basicSalary(e.getBasicSalary())
                .hourlyRate(e.getHourlyRate())
                .bankAccountNumber(e.getBankAccountNumber())
                .taxId(e.getTaxId())
                .isActive(Boolean.TRUE.equals(e.getIsActive()))
                .biometricId(e.getBiometricId())
                .cardNumber(e.getCardNumber())
                .hasDevicePassword(StringUtil.hasText(e.getDevicePassword()))
                .biometricEnrolled(Boolean.TRUE.equals(e.getBiometricEnrolled()))
                .lastDeviceSync(e.getLastDeviceSync())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public LookupDto toLookup(Employee e) {
        return new LookupDto(e.getId(), fullName(e), e.getEmployeeNumber());
    }

    /** PHP Employee::getFullNameAttribute. */
    public static String fullName(Employee e) {
        if (e == null) {
            return null;
        }
        String first = e.getFirstName() == null ? "" : e.getFirstName();
        String last = e.getLastName() == null ? "" : e.getLastName();
        return (first + " " + last).trim();
    }
}
