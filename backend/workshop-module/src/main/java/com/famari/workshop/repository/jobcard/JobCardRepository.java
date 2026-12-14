package com.famari.workshop.repository.jobcard;

import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobCardRepository extends JpaRepository<JobCard, Long>, JpaSpecificationExecutor<JobCard> {

    /** Paged list with vehicle, technician and creator in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"vehicle", "assignedTo", "createdByUser"})
    Page<JobCard> findAll(@Nullable Specification<JobCard> spec, Pageable pageable);

    /** Detail: every many-to-one the screen shows. */
    @EntityGraph(attributePaths = {"vehicle", "assignedTo", "createdByUser", "maintenanceRequest"})
    Optional<JobCard> findWithDetailsById(Long id);

    /** Last number issued with the given prefix (e.g. JC20261208), for the next sequence. */
    Optional<JobCard> findTopByJobCardNumberStartingWithOrderByJobCardNumberDesc(String prefix);

    /** Lookup of job cards that still accept requisitions (not completed / cancelled). */
    List<JobCard> findByStatusNotIn(Collection<JobCardStatus> statuses, Sort sort);
}
