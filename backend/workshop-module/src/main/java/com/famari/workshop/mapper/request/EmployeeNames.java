package com.famari.workshop.mapper.request;

import com.famari.hr.entity.employee.Employee;

/**
 * "First Last" display name of an employee.
 */
public final class EmployeeNames {

    private EmployeeNames() {
    }

    public static String fullName(Employee employee) {
        if (employee == null) {
            return null;
        }
        String first = employee.getFirstName() == null ? "" : employee.getFirstName().trim();
        String last = employee.getLastName() == null ? "" : employee.getLastName().trim();
        return (first + " " + last).trim();
    }
}
