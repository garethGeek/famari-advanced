package com.famari.hr.service.payroll;

import com.famari.hr.dto.payroll.PayrollPreviewDto;
import com.famari.hr.dto.payroll.PayrollRequestDto;
import com.famari.hr.dto.payroll.PayrollRunDetailDto;
import com.famari.hr.dto.payroll.PayrollRunSummaryDto;
import com.famari.hr.dto.payroll.PayrollStatsDto;
import com.famari.hr.enums.payroll.PayrollStatus;
import org.springframework.data.domain.Page;

/**
 * Payroll runs (PHP HRController::payroll / createPayroll / storePayroll; the PHP store was a TODO).
 * A run is the set of payroll_entries sharing one payroll_number.
 */
public interface PayrollService {

    /** Runs, newest first. month (1-12) and year filter on the pay period start. */
    Page<PayrollRunSummaryDto> search(Integer month, Integer year, PayrollStatus status, int page, int size);

    PayrollStatsDto stats();

    PayrollRunDetailDto get(String payrollNumber);

    /** Calculates the run without saving (PHP "Preview Payroll"). */
    PayrollPreviewDto preview(PayrollRequestDto request);

    /** Saves the run as PENDING. */
    PayrollRunDetailDto create(PayrollRequestDto request);

    /** PENDING -> PROCESSED and one payslip per entry. */
    PayrollRunDetailDto process(String payrollNumber);

    /** PENDING -> CANCELLED. */
    PayrollRunDetailDto cancel(String payrollNumber);

    /** Only PENDING or CANCELLED runs (processed runs have payslips). */
    void delete(String payrollNumber);
}
