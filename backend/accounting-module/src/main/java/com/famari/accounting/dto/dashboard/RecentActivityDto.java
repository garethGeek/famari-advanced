package com.famari.accounting.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One line of the dashboard "Recent Activity" feed (journal, payment or invoice). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityDto {

    /** journal, payment or invoice. */
    private String type;
    private Long referenceId;
    private LocalDate date;
    private String description;
    private String details;
    private BigDecimal amount;
}
