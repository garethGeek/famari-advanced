package com.famari.hr.dto.payroll;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** A payroll run with its employee lines. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRunDetailDto {

    private PayrollRunSummaryDto summary;
    private String notes;
    private String createdBy;
    private List<PayrollEntryResponseDto> entries;
}
