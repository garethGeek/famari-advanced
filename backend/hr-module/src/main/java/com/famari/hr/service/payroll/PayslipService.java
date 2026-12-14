package com.famari.hr.service.payroll;

import com.famari.hr.dto.payroll.PayslipResponseDto;
import org.springframework.data.domain.Page;

/** Payslips generated when a payroll run is processed (PHP Payslip model; no PHP screen). */
public interface PayslipService {

    Page<PayslipResponseDto> search(String search, Long employeeId, String payrollNumber, int page, int size);

    PayslipResponseDto getById(Long id);
}
