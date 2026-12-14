package com.famari.dashboard.dto.dashboard;

import com.famari.dashboard.enums.dashboard.RecentActivityType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One entry of the dashboard "Recent Activities" feed (PHP getRecentActivities).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentActivityResponseDto {

    private RecentActivityType type;
    /** Id of the trip, employee, vehicle, customer or maintenance request. */
    private Long referenceId;
    private String title;
    private String description;
    /** Trip or maintenance request status (enum name); null for other types. */
    private String status;
    /** Trip total cost; null for other types. */
    private BigDecimal amount;
    private LocalDateTime occurredAt;
}
