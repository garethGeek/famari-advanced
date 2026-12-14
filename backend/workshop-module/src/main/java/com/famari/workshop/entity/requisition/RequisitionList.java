package com.famari.workshop.entity.requisition;

import com.famari.common.entity.BaseEntity;
import com.famari.uaa.entity.user.User;
import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "requisition_lists" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "requisition_lists",
    indexes = {
        @Index(name = "requisition_lists_created_by_foreign", columnList = "created_by_user_id"),
        @Index(name = "requisition_lists_manager_approved_by_foreign", columnList = "manager_approved_by"),
        @Index(name = "requisition_lists_head_approved_by_foreign", columnList = "head_approved_by"),
        @Index(name = "requisition_lists_requisition_number_index", columnList = "requisition_number"),
        @Index(name = "requisition_lists_job_card_id_index", columnList = "job_card_id"),
        @Index(name = "requisition_lists_status_index", columnList = "status"),
        @Index(name = "requisition_lists_created_at_index", columnList = "created_at")
    })
public class RequisitionList extends BaseEntity {

    @Column(name = "requisition_number", nullable = false, unique = true, length = 255)
    private String requisitionNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_card_id", nullable = false)
    private JobCard jobCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_approved_by")
    private User managerApprovedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_approved_by")
    private User headApprovedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private RequisitionListStatus status = RequisitionListStatus.DRAFT;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = new BigDecimal("0.00");

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "manager_remarks", columnDefinition = "TEXT")
    private String managerRemarks;

    @Column(name = "head_remarks", columnDefinition = "TEXT")
    private String headRemarks;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "manager_approved_at")
    private LocalDateTime managerApprovedAt;

    @Column(name = "manager_rejected_at")
    private LocalDateTime managerRejectedAt;

    @Column(name = "head_approved_at")
    private LocalDateTime headApprovedAt;

    @Column(name = "head_rejected_at")
    private LocalDateTime headRejectedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "requisitionList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequisitionListItem> items = new ArrayList<>();
}
