package com.famari.tracking.util;

import com.famari.tracking.entity.gps.GpsData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;

/**
 * Distance and speed calculations on GPS points (PHP GpsData::distanceTo / haversineDistance).
 */
public final class GeoUtil {

    /** Earth's radius in kilometres (PHP: 6371). */
    private static final double EARTH_RADIUS_KM = 6371;

    private GeoUtil() {
    }

    /** Great-circle distance in kilometres between two coordinates (haversine formula). */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /** Distance in kilometres from one GPS point to another. */
    public static double distanceKm(GpsData from, GpsData to) {
        return haversineKm(from.getLatitude().doubleValue(), from.getLongitude().doubleValue(),
                to.getLatitude().doubleValue(), to.getLongitude().doubleValue());
    }

    /**
     * Distance, top speed and average speed of a track. Points must be ordered by GPS time;
     * points without a valid fix are ignored. Average speed = distance / time between first and last point.
     */
    public static TrackStats stats(List<GpsData> points) {
        double distance = 0;
        int maxSpeed = 0;
        GpsData first = null;
        GpsData previous = null;
        int valid = 0;
        for (GpsData point : points) {
            if (!Boolean.TRUE.equals(point.getValidFix()) || point.getLatitude() == null || point.getLongitude() == null) {
                continue;
            }
            valid++;
            if (first == null) {
                first = point;
            }
            if (previous != null) {
                distance += distanceKm(previous, point);
            }
            if (point.getSpeed() != null) {
                maxSpeed = Math.max(maxSpeed, point.getSpeed());
            }
            previous = point;
        }
        long minutes = 0;
        int avgSpeed = 0;
        if (first != null && previous != first) {
            Duration duration = Duration.between(first.getGpsTime(), previous.getGpsTime());
            minutes = Math.max(0, duration.toMinutes());
            double hours = duration.toMillis() / 3_600_000d;
            avgSpeed = hours > 0 ? (int) Math.round(distance / hours) : 0;
        }
        return new TrackStats(BigDecimal.valueOf(distance).setScale(2, RoundingMode.HALF_UP), maxSpeed, avgSpeed, minutes, valid);
    }

    /**
     * @param distanceKm      sum of the distances between consecutive valid points
     * @param maxSpeed        highest reported speed (km/h)
     * @param avgSpeed        distance / elapsed time (km/h)
     * @param durationMinutes time between the first and the last valid point
     * @param validPoints     number of points with a valid fix
     */
    public record TrackStats(BigDecimal distanceKm, int maxSpeed, int avgSpeed, long durationMinutes, int validPoints) {
    }
}
