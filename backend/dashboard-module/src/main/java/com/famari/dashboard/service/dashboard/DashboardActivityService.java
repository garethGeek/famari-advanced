package com.famari.dashboard.service.dashboard;

import com.famari.dashboard.dto.dashboard.RecentActivityResponseDto;
import com.famari.dashboard.dto.dashboard.UpcomingMaintenanceResponseDto;
import com.famari.dashboard.dto.dashboard.VehicleActivityResponseDto;

import java.util.List;

/**
 * Dashboard tables and feed (PHP DashboardController getVehicleActivities, getRecentActivities, getUpcomingMaintenance).
 */
public interface DashboardActivityService {

    /** First 10 vehicles with their driver, derived status and last trip; vehicles on a trip first. */
    List<VehicleActivityResponseDto> getVehicleActivities();

    /** Up to 6 trips, employees, vehicles, customers and maintenance requests created in the last 7 days, newest first. */
    List<RecentActivityResponseDto> getRecentActivities();

    /** Up to 10 maintenance schedules and next-service dates due in the next 30 days, soonest first. */
    List<UpcomingMaintenanceResponseDto> getUpcomingMaintenance();
}
