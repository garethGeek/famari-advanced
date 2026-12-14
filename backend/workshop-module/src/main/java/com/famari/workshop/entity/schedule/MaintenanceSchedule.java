package com.famari.workshop.entity.schedule;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "maintenance_schedules" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "maintenance_schedules",
    indexes = {
        @Index(name = "maintenance_schedules_vehicle_id_index", columnList = "vehicle_id"),
        @Index(name = "maintenance_schedules_scheduled_date_index", columnList = "scheduled_date"),
        @Index(name = "maintenance_schedules_status_index", columnList = "status")
    })
public class MaintenanceSchedule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "schedule_type", nullable = false, length = 255)
    private String scheduleType;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDateTime scheduledDate;

    @Column(name = "next_service_date")
    private LocalDateTime nextServiceDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "estimated_hours", precision = 5, scale = 2)
    private BigDecimal estimatedHours;

    @Column(name = "assigned_to", length = 255)
    private String assignedTo;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 50)
    private MaintenanceSchedulePriority priority = MaintenanceSchedulePriority.NORMAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private MaintenanceScheduleStatus status = MaintenanceScheduleStatus.SCHEDULED;
}
