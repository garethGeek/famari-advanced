package com.famari.hr.entity.payroll;

import com.famari.common.entity.BaseEntity;
import com.famari.hr.entity.employee.Employee;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "payslips": generated when a payroll run is processed (one per payroll entry).
 * Columns come from the PHP Payslip model ($fillable/$casts); the MySQL table only had id/timestamps.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "payslips",
    uniqueConstraints = {
        @UniqueConstraint(name = "payslips_payslip_number_unique", columnNames = {"payslip_number"}),
        @UniqueConstraint(name = "payslips_payroll_entry_id_unique", columnNames = {"payroll_entry_id"})
    },
    indexes = {
        @Index(name = "payslips_employee_id_index", columnList = "employee_id")
    })
public class Payslip extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_entry_id", nullable = false)
    private PayrollEntry payrollEntry;

    @Column(name = "payslip_number", nullable = false, length = 30)
    private String payslipNumber;

    @Column(name = "generated_date", nullable = false)
    private LocalDate generatedDate;

    @Column(name = "file_path", length = 255)
    private String filePath;

    @Column(name = "is_sent", nullable = false)
    private Boolean isSent = false;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}
