package com.famari.tracking.repository.gps;

import com.famari.tracking.entity.gps.GpsData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * gps_data grows fast: every query here filters on (vehicle_id, gps_time) or (tracking_device_id, gps_time),
 * which are indexed, and history reads are limited with a Pageable.
 */
@Repository
public interface GpsDataRepository extends JpaRepository<GpsData, Long>, JpaSpecificationExecutor<GpsData> {

    /**
     * Latest GPS record of each device (PHP TrackingDevice::latestGpsData, latestOfMany('gps_time')).
     * One backward index scan per device through the (tracking_device_id, gps_time) index.
     */
    @Query(value = """
            SELECT g.* FROM tracking_devices d
            CROSS JOIN LATERAL (
                SELECT x.* FROM gps_data x
                WHERE x.tracking_device_id = d.id
                ORDER BY x.gps_time DESC, x.id DESC
                LIMIT 1
            ) g
            WHERE d.id IN (:deviceIds)
            """, nativeQuery = true)
    List<GpsData> findLatestForDevices(@Param("deviceIds") Collection<Long> deviceIds);

    @Query("""
            select g from GpsData g
            where g.vehicle.id = :vehicleId and g.gpsTime between :from and :to
              and (g.validFix = true or :validOnly = false)
            order by g.gpsTime asc, g.id asc
            """)
    List<GpsData> findVehicleTrack(@Param("vehicleId") Long vehicleId, @Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to, @Param("validOnly") boolean validOnly, Pageable limit);

    @Query("""
            select count(g) from GpsData g
            where g.vehicle.id = :vehicleId and g.gpsTime between :from and :to
              and (g.validFix = true or :validOnly = false)
            """)
    long countVehicleTrack(@Param("vehicleId") Long vehicleId, @Param("from") LocalDateTime from,
                           @Param("to") LocalDateTime to, @Param("validOnly") boolean validOnly);

    @Query("""
            select g from GpsData g
            where g.trackingDevice.id = :deviceId and g.gpsTime between :from and :to
              and (g.validFix = true or :validOnly = false)
            order by g.gpsTime asc, g.id asc
            """)
    List<GpsData> findDeviceTrack(@Param("deviceId") Long deviceId, @Param("from") LocalDateTime from,
                                  @Param("to") LocalDateTime to, @Param("validOnly") boolean validOnly, Pageable limit);

    @Query("""
            select count(g) from GpsData g
            where g.trackingDevice.id = :deviceId and g.gpsTime between :from and :to
              and (g.validFix = true or :validOnly = false)
            """)
    long countDeviceTrack(@Param("deviceId") Long deviceId, @Param("from") LocalDateTime from,
                          @Param("to") LocalDateTime to, @Param("validOnly") boolean validOnly);

    /** GPS history goes with its device (PHP foreign key ON DELETE CASCADE). */
    @Modifying
    @Query("delete from GpsData g where g.trackingDevice.id = :deviceId")
    int deleteByTrackingDeviceId(@Param("deviceId") Long deviceId);
}
