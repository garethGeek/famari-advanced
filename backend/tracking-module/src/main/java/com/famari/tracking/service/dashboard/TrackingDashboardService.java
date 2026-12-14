package com.famari.tracking.service.dashboard;

import com.famari.tracking.dto.dashboard.TrackingDashboardResponseDto;
import com.famari.tracking.dto.dashboard.VehicleTrackingStatusDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Tracking dashboard (PHP VehicleTrackingController@index).
 */
public interface TrackingDashboardService {

    /** Stat cards and the online devices panel. */
    TrackingDashboardResponseDto getDashboard();

    /** Vehicle status table: every vehicle with its device, online state and fuel level. */
    Page<VehicleTrackingStatusDto> vehicleStatuses(String search, Pageable pageable);
}
