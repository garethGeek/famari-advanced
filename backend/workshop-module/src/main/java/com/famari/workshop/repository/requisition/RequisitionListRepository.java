package com.famari.workshop.repository.requisition;

import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RequisitionListRepository extends JpaRepository<RequisitionList, Long>, JpaSpecificationExecutor<RequisitionList> {

    /** Paged list with job card, vehicle and the three users in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"jobCard", "jobCard.vehicle", "createdByUser", "managerApprovedBy", "headApprovedBy"})
    Page<RequisitionList> findAll(@Nullable Specification<RequisitionList> spec, Pageable pageable);

    /** Approval queues (manager_pending / head_pending). */
    @EntityGraph(attributePaths = {"jobCard", "jobCard.vehicle", "createdByUser", "managerApprovedBy", "headApprovedBy"})
    Page<RequisitionList> findByStatus(RequisitionListStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"jobCard", "jobCard.vehicle", "createdByUser", "managerApprovedBy", "headApprovedBy"})
    Optional<RequisitionList> findWithDetailsById(Long id);

    /** Last number issued with the given prefix (e.g. REQ20261208), for the next sequence. */
    Optional<RequisitionList> findTopByRequisitionNumberStartingWithOrderByRequisitionNumberDesc(String prefix);

    /** Requisitions of one job card, newest first (job card detail, start/complete rules). */
    List<RequisitionList> findByJobCardIdOrderByCreatedAtDesc(Long jobCardId);

    long countByJobCardId(Long jobCardId);
}
