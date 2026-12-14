package com.famari.accounting.repository.budget;

/** Number of lines of one budget. */
public interface BudgetLineCountView {

    Long getBudgetId();

    Long getLineCount();
}
