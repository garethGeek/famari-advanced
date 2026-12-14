package com.famari.workshop.dto.jobcard;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Close a job card (PHP JobCardController@markAsCompleted validation). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardCompleteRequestDto {

    @NotBlank(message = "Work summary is required")
    private String workSummary;

    @DecimalMin(value = "0", message = "Actual cost cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Actual cost must have at most 8 digits and 2 decimals")
    private BigDecimal actualCost;

    @Min(value = 0, message = "Actual hours cannot be negative")
    private Integer actualHours;

    /** Additional notes, appended to the job card notes. */
    private String notes;
}
