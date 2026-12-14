package com.famari.workshop.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Statistic cards of the requests list (PHP MaintenanceWorkflowController::index $statistics).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequestStatsDto {

    private long pending;
    /** Inspecting, parts requested, approved or in progress. */
    private long inProgress;
    private long completed;
    /** Spare part requests waiting for a decision. */
    private long partsPending;
}
