package com.famari.hr.entity.attendance;

import com.famari.common.entity.BaseEntity;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.enums.attendance.AttendanceStatus;
import com.famari.uaa.entity.user.User;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "attendances" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "attendances",
    uniqueConstraints = {
        @UniqueConstraint(name = "attendances_employee_id_attendance_date_unique", columnNames = {"employee_id", "attendance_date"})
    },
    indexes = {
        @Index(name = "attendances_created_by_foreign", columnList = "created_by_user_id"),
        @Index(name = "attendances_employee_id_attendance_date_index", columnList = "employee_id, attendance_date"),
        @Index(name = "attendances_attendance_date_index", columnList = "attendance_date"),
        @Index(name = "attendances_device_id_index", columnList = "device_id")
    })
public class Attendance extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "employee_number", length = 255)
    private String employeeNumber;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "check_in_time")
    private LocalTime checkInTime;

    @Column(name = "check_out_time")
    private LocalTime checkOutTime;

    @Column(name = "total_hours", nullable = false)
    private Integer totalHours = 0;

    @Column(name = "overtime_hours", nullable = false)
    private Integer overtimeHours = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "device_id", length = 255)
    private String deviceId;

    @Column(name = "device_serial", length = 255)
    private String deviceSerial;

    @Column(name = "is_manual_entry", nullable = false)
    private Boolean isManualEntry = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;
}
