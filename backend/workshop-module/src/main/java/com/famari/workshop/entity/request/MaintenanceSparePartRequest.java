package com.famari.workshop.entity.request;

import com.famari.common.entity.BaseEntity;
import com.famari.hr.entity.employee.Employee;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "maintenance_spare_part_requests" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "maintenance_spare_part_requests",
    indexes = {
        @Index(name = "maintenance_spare_part_requests_maintenance_request_id_foreign", columnList = "maintenance_request_id"),
        @Index(name = "maintenance_spare_part_requests_spare_part_id_foreign", columnList = "spare_part_id"),
        @Index(name = "maintenance_spare_part_requests_approved_by_foreign", columnList = "approved_by")
    })
public class MaintenanceSparePartRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_request_id", nullable = false)
    private MaintenanceRequest maintenanceRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spare_part_id", nullable = false)
    private SparePart sparePart;

    @Column(name = "quantity_requested", nullable = false)
    private Integer quantityRequested;

    @Column(name = "quantity_approved")
    private Integer quantityApproved;

    @Column(name = "quantity_used")
    private Integer quantityUsed;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private MaintenanceSparePartRequestStatus status = MaintenanceSparePartRequestStatus.REQUESTED;

    @Column(name = "justification", columnDefinition = "TEXT")
    private String justification;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "actual_cost", precision = 10, scale = 2)
    private BigDecimal actualCost;

    @Column(name = "requested_date", nullable = false)
    private LocalDateTime requestedDate = LocalDateTime.now();

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private Employee approvedBy;

    @Column(name = "approval_notes", columnDefinition = "TEXT")
    private String approvalNotes;
}
