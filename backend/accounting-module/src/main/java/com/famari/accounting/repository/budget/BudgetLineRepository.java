package com.famari.accounting.repository.budget;

import com.famari.accounting.entity.budget.BudgetLine;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BudgetLineRepository extends JpaRepository<BudgetLine, Long>, JpaSpecificationExecutor<BudgetLine> {

    @Query("select l.budget.id as budgetId, count(l) as lineCount from BudgetLine l where l.budget.id in :budgetIds group by l.budget.id")
    List<BudgetLineCountView> countByBudgetIds(@Param("budgetIds") Collection<Long> budgetIds);

    /** Actuals of every line of the given budgets: posted movements on the line's account within the budget dates. */
    @Query("select l.id as lineId, coalesce(sum(d.debitAmount), 0) as debit, coalesce(sum(d.creditAmount), 0) as credit "
            + "from BudgetLine l join l.budget b, JournalEntryDetail d join d.journalEntry je "
            + "where d.account.id = l.chartOfAccount.id and je.status in :statuses "
            + "and je.transactionDate between b.startDate and b.endDate and b.id in :budgetIds group by l.id")
    List<BudgetLineMovementView> sumActuals(@Param("budgetIds") Collection<Long> budgetIds,
                                            @Param("statuses") Collection<JournalEntryStatus> statuses);
}
