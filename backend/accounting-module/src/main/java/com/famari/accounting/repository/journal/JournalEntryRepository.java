package com.famari.accounting.repository.journal;

import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long>, JpaSpecificationExecutor<JournalEntry> {

    @Override
    @EntityGraph(attributePaths = {"createdByUser"})
    Page<JournalEntry> findAll(Specification<JournalEntry> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"details", "details.account", "createdByUser", "approvedBy", "reversedBy"})
    @Query("select j from JournalEntry j where j.id = :id")
    Optional<JournalEntry> findWithDetailsById(@Param("id") Long id);

    /** Locks the entry so it cannot be posted, reversed or deleted twice at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from JournalEntry j where j.id = :id")
    Optional<JournalEntry> findByIdForUpdate(@Param("id") Long id);

    Optional<JournalEntry> findTopByJournalNumberStartingWithOrderByJournalNumberDesc(String prefix);

    long countByStatus(JournalEntryStatus status);

    List<JournalEntry> findTop5ByOrderByTransactionDateDescIdDesc();
}
