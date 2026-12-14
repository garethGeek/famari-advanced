package com.famari.workshop.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Close a maintenance request (PHP MaintenanceWorkflowController::completeWork).
 * completion_notes -> final_report, final_cost -> actual_cost, completion_date -> completed_date.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompleteWorkRequestDto {

    @NotBlank(message = "Completion notes are required")
    @Size(max = 10000, message = "Completion notes may not be longer than 10000 characters")
    private String completionNotes;

    @DecimalMin(value = "0", message = "Final cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Final cost may have at most 8 digits and 2 decimals")
    private BigDecimal finalCost;

    @NotNull(message = "Completion date is required")
    @PastOrPresent(message = "The completion date may not be in the future")
    private LocalDate completionDate;
}
