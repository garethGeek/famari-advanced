package com.famari.hr.mapper.payroll;

import com.famari.hr.dto.payroll.PayrollEntryResponseDto;
import com.famari.hr.dto.payroll.PayslipResponseDto;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.entity.payroll.PayrollEntry;
import com.famari.hr.entity.payroll.Payslip;
import com.famari.hr.mapper.employee.EmployeeMapper;
import org.springframework.stereotype.Component;

/** Payroll entries and payslips -> DTOs. Call inside a transaction (employee is lazy). */
@Component
public class PayrollMapper {

    /** @param payslip the entry's payslip, or null (pending runs and previews have none) */
    public PayrollEntryResponseDto toEntryDto(PayrollEntry p, Payslip payslip) {
        Employee e = p.getEmployee();
        return PayrollEntryResponseDto.builder()
                .id(p.getId())
                .employeeId(e.getId())
                .employeeNumber(e.getEmployeeNumber())
                .employeeName(EmployeeMapper.fullName(e))
                .department(e.getDepartment())
                .position(e.getPosition())
                .basicSalary(e.getBasicSalary())
                .hourlyRate(e.getHourlyRate())
                .basicPay(p.getBasicPay())
                .overtimeHours(p.getOvertimeHours())
                .overtimePay(p.getOvertimePay())
                .allowances(p.getAllowances())
                .bonus(p.getBonus())
                .commission(p.getCommission())
                .grossPay(p.getGrossPay())
                .taxDeduction(p.getTaxDeduction())
                .nssfDeduction(p.getNssfDeduction())
                .nhifDeduction(p.getNhifDeduction())
                .otherDeductions(p.getOtherDeductions())
                .totalDeductions(p.getTotalDeductions())
                .netPay(p.getNetPay())
                .status(p.getStatus())
                .payslipId(payslip == null ? null : payslip.getId())
                .payslipNumber(payslip == null ? null : payslip.getPayslipNumber())
                .build();
    }

    public PayslipResponseDto toPayslipDto(Payslip s) {
        Employee e = s.getEmployee();
        PayrollEntry p = s.getPayrollEntry();
        return PayslipResponseDto.builder()
                .id(s.getId())
                .payslipNumber(s.getPayslipNumber())
                .generatedDate(s.getGeneratedDate())
                .filePath(s.getFilePath())
                .isSent(Boolean.TRUE.equals(s.getIsSent()))
                .sentAt(s.getSentAt())
                .employeeId(e.getId())
                .employeeNumber(e.getEmployeeNumber())
                .employeeName(EmployeeMapper.fullName(e))
                .department(e.getDepartment())
                .position(e.getPosition())
                .bankAccountNumber(e.getBankAccountNumber())
                .taxId(e.getTaxId())
                .payrollEntryId(p.getId())
                .payrollNumber(p.getPayrollNumber())
                .payrollType(p.getPayrollType())
                .payPeriodStart(p.getPayPeriodStart())
                .payPeriodEnd(p.getPayPeriodEnd())
                .payDate(p.getPayDate())
                .basicPay(p.getBasicPay())
                .overtimeHours(p.getOvertimeHours())
                .overtimePay(p.getOvertimePay())
                .allowances(p.getAllowances())
                .bonus(p.getBonus())
                .commission(p.getCommission())
                .grossPay(p.getGrossPay())
                .taxDeduction(p.getTaxDeduction())
                .nssfDeduction(p.getNssfDeduction())
                .nhifDeduction(p.getNhifDeduction())
                .otherDeductions(p.getOtherDeductions())
                .totalDeductions(p.getTotalDeductions())
                .netPay(p.getNetPay())
                .build();
    }
}
