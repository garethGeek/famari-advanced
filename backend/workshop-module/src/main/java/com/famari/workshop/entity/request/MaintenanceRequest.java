package com.famari.workshop.entity.request;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "maintenance_requests" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "maintenance_requests",
    indexes = {
        @Index(name = "maintenance_requests_vehicle_id_foreign", columnList = "vehicle_id"),
        @Index(name = "maintenance_requests_requested_by_foreign", columnList = "requested_by"),
        @Index(name = "maintenance_requests_assigned_to_foreign", columnList = "assigned_to")
    })
public class MaintenanceRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "requested_by", nullable = false, length = 255)
    private String requestedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private Employee assignedTo;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 50)
    private MaintenanceRequestPriority priority = MaintenanceRequestPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false, length = 50)
    private MaintenanceRequestMaintenanceType maintenanceType = MaintenanceRequestMaintenanceType.ROUTINE;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private MaintenanceRequestStatus status = MaintenanceRequestStatus.PENDING;

    @Column(name = "requested_date", nullable = false)
    private LocalDateTime requestedDate = LocalDateTime.now();

    @Column(name = "scheduled_date")
    private LocalDateTime scheduledDate;

    @Column(name = "estimated_hours", precision = 8, scale = 2)
    private BigDecimal estimatedHours;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "started_date")
    private LocalDateTime startedDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "initial_diagnosis", columnDefinition = "TEXT")
    private String initialDiagnosis;

    @Column(name = "final_report", columnDefinition = "TEXT")
    private String finalReport;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 10, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "current_mileage")
    private Integer currentMileage;

    /** Hours actually worked, entered with the diagnosis (PHP form field actual_hours; column added in the port). */
    @Column(name = "actual_hours", precision = 8, scale = 2)
    private BigDecimal actualHours;

    @OneToMany(mappedBy = "maintenanceRequest")
    private List<MaintenanceSparePartRequest> sparePartRequests = new ArrayList<>();
}
