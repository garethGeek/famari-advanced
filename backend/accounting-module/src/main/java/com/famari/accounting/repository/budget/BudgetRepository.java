package com.famari.accounting.repository.budget;

import com.famari.accounting.entity.budget.Budget;
import com.famari.accounting.enums.budget.BudgetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long>, JpaSpecificationExecutor<Budget> {

    @Query("select distinct b from Budget b left join fetch b.lines l left join fetch l.chartOfAccount where b.id = :id")
    Optional<Budget> findWithLinesById(@Param("id") Long id);

    @Query("select distinct b from Budget b left join fetch b.lines l left join fetch l.chartOfAccount order by b.startDate desc")
    List<Budget> findAllWithLines();

    long countByStatus(BudgetStatus status);

    /** Budgets whose period overlaps [from, to]. */
    @Query("select count(b) from Budget b where b.startDate <= :to and b.endDate >= :from")
    long countOverlapping(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select coalesce(sum(b.totalAmount), 0) from Budget b")
    BigDecimal sumTotalAmount();
}
