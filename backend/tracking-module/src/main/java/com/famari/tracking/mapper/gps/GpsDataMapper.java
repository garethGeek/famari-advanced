package com.famari.tracking.mapper.gps;

import com.famari.tracking.dto.gps.GpsPointDto;
import com.famari.tracking.dto.gps.GpsTrackStatsDto;
import com.famari.tracking.entity.gps.GpsData;
import com.famari.tracking.util.GeoUtil;
import org.springframework.stereotype.Component;

/**
 * GpsData entity -> DTOs.
 */
@Component
public class GpsDataMapper {

    public GpsPointDto toPoint(GpsData gps) {
        return GpsPointDto.builder()
                .id(gps.getId())
                .latitude(gps.getLatitude())
                .longitude(gps.getLongitude())
                .speed(gps.getSpeed())
                .heading(gps.getHeading())
                .altitude(gps.getAltitude())
                .satellites(gps.getSatellites())
                .hdop(gps.getHdop())
                .validFix(gps.getValidFix())
                .address(gps.getAddress())
                .gpsTime(gps.getGpsTime())
                .odometer(gps.getOdometer())
                .fuelLevel(gps.getFuelLevel())
                .ignition(gps.getIgnition())
                .build();
    }

    public GpsTrackStatsDto toStats(GeoUtil.TrackStats stats) {
        return GpsTrackStatsDto.builder()
                .distanceKm(stats.distanceKm())
                .maxSpeed(stats.maxSpeed())
                .avgSpeed(stats.avgSpeed())
                .durationMinutes(stats.durationMinutes())
                .validPoints(stats.validPoints())
                .build();
    }
}
