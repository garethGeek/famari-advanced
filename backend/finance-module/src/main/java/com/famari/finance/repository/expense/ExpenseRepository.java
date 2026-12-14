package com.famari.finance.repository.expense;

import com.famari.finance.entity.expense.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    /** List page: vehicle fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = {"vehicle"})
    Page<Expense> findAll(Specification<Expense> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"vehicle"})
    Optional<Expense> findWithVehicleById(Long id);

    @Query("select sum(e.amount) from Expense e")
    BigDecimal sumAmount();

    @Query("select sum(e.amount) from Expense e where e.expenseDate between :from and :to")
    BigDecimal sumAmountBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** One row per (year, month) that has expenses. */
    @Query("select distinct extract(year from e.expenseDate), extract(month from e.expenseDate) from Expense e")
    List<Object[]> findDistinctMonths();

    /** [category, sum(amount), count] per category, biggest first. */
    @Query("select e.category, sum(e.amount), count(e) from Expense e group by e.category order by sum(e.amount) desc")
    List<Object[]> sumByCategory();
}
