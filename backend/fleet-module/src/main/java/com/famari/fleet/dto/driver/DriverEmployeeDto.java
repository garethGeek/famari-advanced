package com.famari.fleet.dto.driver;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Employee details for registering a staff driver
 * (PHP createDriver employee dropdown and FleetController::getEmployeeDetails).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverEmployeeDto {

    private Long id;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String position;
}
