package com.famari.tracking.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Distance and fuel of the trips started on one day.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyActivityDto {

    private LocalDate date;
    /** "Dec 08". */
    private String label;
    private BigDecimal distance;
    private BigDecimal fuel;
}
