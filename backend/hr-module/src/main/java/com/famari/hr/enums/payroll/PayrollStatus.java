package com.famari.hr.enums.payroll;

/**
 * Status of a payroll run (all entries of one run share it). PHP payroll screen filters:
 * pending, processed, cancelled.
 */
public enum PayrollStatus {
    PENDING,
    PROCESSED,
    CANCELLED
}
