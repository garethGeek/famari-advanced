package com.famari.workshop.entity.jobcard;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.uaa.entity.user.User;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.enums.jobcard.JobCardPriority;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "job_cards" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "job_cards",
    indexes = {
        @Index(name = "job_cards_maintenance_request_id_foreign", columnList = "maintenance_request_id"),
        @Index(name = "job_cards_created_by_foreign", columnList = "created_by_user_id"),
        @Index(name = "job_cards_assigned_to_foreign", columnList = "assigned_to"),
        @Index(name = "job_cards_job_card_number_index", columnList = "job_card_number"),
        @Index(name = "job_cards_vehicle_id_index", columnList = "vehicle_id"),
        @Index(name = "job_cards_status_index", columnList = "status"),
        @Index(name = "job_cards_created_at_index", columnList = "created_at")
    })
public class JobCard extends BaseEntity {

    @Column(name = "job_card_number", nullable = false, unique = true, length = 255)
    private String jobCardNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_request_id")
    private MaintenanceRequest maintenanceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private Employee assignedTo;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 50)
    private JobCardPriority priority = JobCardPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private JobCardStatus status = JobCardStatus.CREATED;

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "work_summary", columnDefinition = "TEXT")
    private String workSummary;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 10, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "estimated_hours")
    private Integer estimatedHours;

    @Column(name = "actual_hours")
    private Integer actualHours;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "current_mileage")
    private Integer currentMileage;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "jobCard")
    private List<RequisitionList> requisitions = new ArrayList<>();
}
