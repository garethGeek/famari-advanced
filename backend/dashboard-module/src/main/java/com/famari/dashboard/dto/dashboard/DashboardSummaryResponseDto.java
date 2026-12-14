package com.famari.dashboard.dto.dashboard;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * All dashboard KPIs in one response (PHP DashboardController@index $stats, without the three lists).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponseDto {

    /** False when there are no vehicles, customers, drivers or employees yet (shows the welcome message). */
    private boolean hasData;
    private LocalDateTime generatedAt;
    private FleetStatsDto fleet;
    private TripStatsDto trips;
    private FinanceStatsDto finance;
    private MaintenanceStatsDto maintenance;
    private FuelStatsDto fuel;
    private HrStatsDto hr;
    private CustomerStatsDto customers;
    private InventoryStatsDto inventory;
    private BankingStatsDto banking;
    private TrackingStatsDto tracking;
}
