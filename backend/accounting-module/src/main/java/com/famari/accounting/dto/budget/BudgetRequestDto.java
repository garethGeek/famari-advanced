package com.famari.accounting.dto.budget;

import com.famari.accounting.enums.budget.BudgetStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** Create/update a budget (PHP AccountingController@storeBudget / updateBudget). The end date must be after the start date. */
@Data
public class BudgetRequestDto {

    @NotBlank
    @Size(max = 255)
    private String budgetName;

    @NotBlank
    @Size(max = 100)
    private String budgetPeriod;

    @Size(max = 2000)
    private String description;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    /** Defaults to DRAFT on create; unchanged when omitted on update. */
    private BudgetStatus status;

    @NotEmpty
    @Valid
    private List<BudgetLineRequestDto> budgetLines;
}
