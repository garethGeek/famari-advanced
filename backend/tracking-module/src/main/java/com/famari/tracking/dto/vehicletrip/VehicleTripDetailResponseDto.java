package com.famari.tracking.dto.vehicletrip;

import com.famari.tracking.dto.gps.GpsPointDto;
import com.famari.tracking.dto.gps.GpsTrackStatsDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Trip details with the GPS route recorded for the vehicle between the trip's start and end
 * (PHP VehicleTrackingController@showTrip).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTripDetailResponseDto {

    private VehicleTripResponseDto trip;
    /** GPS points stored for the trip window. */
    private long totalGpsPoints;
    /** True when the route was cut at the configured maximum number of points. */
    private boolean routeTruncated;
    /** Distance / speeds calculated from the route points. */
    private GpsTrackStatsDto gpsStats;
    /** Route points, oldest first. */
    private List<GpsPointDto> route;
}
