package com.famari.tracking.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Tracking dashboard: stat cards and online devices. The vehicle status table is paged separately
 * (GET /tracking/dashboard/vehicles).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingDashboardResponseDto {

    private TrackingStatsDto stats;
    private List<OnlineDeviceDto> onlineDevices;
}
