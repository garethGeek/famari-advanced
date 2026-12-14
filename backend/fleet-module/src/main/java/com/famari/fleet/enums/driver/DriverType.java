package com.famari.fleet.enums.driver;

/**
 * Whether a driver is a staff member (linked to an employee) or an external contractor
 * (PHP Driver::getDriverTypeAttribute: employee_id ? 'Employee' : 'External'). Not stored.
 */
public enum DriverType {
    EMPLOYEE,
    EXTERNAL
}
