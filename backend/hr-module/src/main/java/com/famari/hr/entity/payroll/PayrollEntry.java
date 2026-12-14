package com.famari.hr.entity.payroll;

import com.famari.common.entity.BaseEntity;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.enums.payroll.PayrollStatus;
import com.famari.hr.enums.payroll.PayrollType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "payroll_entries": one employee's pay for one payroll run.
 * <p>
 * The MySQL table only had id/timestamps (the PHP feature was unfinished); the columns below come
 * from the PHP PayrollEntry model ($fillable/$casts) plus payroll_number, payroll_type, bonus,
 * commission, notes and processed_at, which the PHP payroll screens show.
 * journal_entry_id is a plain id because the accounting module depends on HR, not the reverse.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "payroll_entries",
    uniqueConstraints = {
        @UniqueConstraint(name = "payroll_entries_run_employee_unique", columnNames = {"payroll_number", "employee_id"})
    },
    indexes = {
        @Index(name = "payroll_entries_payroll_number_index", columnList = "payroll_number"),
        @Index(name = "payroll_entries_employee_id_index", columnList = "employee_id"),
        @Index(name = "payroll_entries_status_index", columnList = "status")
    })
public class PayrollEntry extends BaseEntity {

    /** Reference of the payroll run, e.g. PAY-202612-0001 (shared by all entries of the run). */
    @Column(name = "payroll_number", nullable = false, length = 30)
    private String payrollNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "payroll_type", nullable = false, length = 30)
    private PayrollType payrollType = PayrollType.REGULAR;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "pay_period_start", nullable = false)
    private LocalDate payPeriodStart;

    @Column(name = "pay_period_end", nullable = false)
    private LocalDate payPeriodEnd;

    @Column(name = "pay_date", nullable = false)
    private LocalDate payDate;

    @Column(name = "basic_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal basicPay = BigDecimal.ZERO;

    @Column(name = "overtime_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @Column(name = "overtime_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal overtimePay = BigDecimal.ZERO;

    @Column(name = "allowances", nullable = false, precision = 12, scale = 2)
    private BigDecimal allowances = BigDecimal.ZERO;

    @Column(name = "bonus", nullable = false, precision = 12, scale = 2)
    private BigDecimal bonus = BigDecimal.ZERO;

    @Column(name = "commission", nullable = false, precision = 12, scale = 2)
    private BigDecimal commission = BigDecimal.ZERO;

    @Column(name = "gross_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal grossPay = BigDecimal.ZERO;

    @Column(name = "tax_deduction", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxDeduction = BigDecimal.ZERO;

    @Column(name = "nssf_deduction", nullable = false, precision = 12, scale = 2)
    private BigDecimal nssfDeduction = BigDecimal.ZERO;

    @Column(name = "nhif_deduction", nullable = false, precision = 12, scale = 2)
    private BigDecimal nhifDeduction = BigDecimal.ZERO;

    @Column(name = "other_deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal otherDeductions = BigDecimal.ZERO;

    @Column(name = "total_deductions", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDeductions = BigDecimal.ZERO;

    @Column(name = "net_pay", nullable = false, precision = 12, scale = 2)
    private BigDecimal netPay = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PayrollStatus status = PayrollStatus.PENDING;

    /** journal_entries.id once the run is posted to accounting (set by the accounting module). */
    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;
}
