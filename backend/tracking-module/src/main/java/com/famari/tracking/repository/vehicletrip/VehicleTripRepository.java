package com.famari.tracking.repository.vehicletrip;

import com.famari.tracking.dto.report.TripReportRow;
import com.famari.tracking.entity.vehicletrip.VehicleTrip;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleTripRepository extends JpaRepository<VehicleTrip, Long>, JpaSpecificationExecutor<VehicleTrip>,
        VehicleTripRepositoryCustom {

    @Override
    @EntityGraph(attributePaths = {"vehicle", "driver", "trackingDevice"})
    Page<VehicleTrip> findAll(@Nullable Specification<VehicleTrip> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"vehicle", "driver", "trackingDevice"})
    Optional<VehicleTrip> findWithRelationsById(Long id);

    long countByStatus(VehicleTripStatus status);

    /** Trips started in the range, as light rows for the reports. */
    @Query("""
            select new com.famari.tracking.dto.report.TripReportRow(
                t.vehicle.id, t.startTime, t.endTime, t.distanceKm, t.fuelConsumed, t.status)
            from VehicleTrip t
            where t.startTime between :from and :to
            """)
    List<TripReportRow> findReportRows(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("""
            select new com.famari.tracking.dto.report.TripReportRow(
                t.vehicle.id, t.startTime, t.endTime, t.distanceKm, t.fuelConsumed, t.status)
            from VehicleTrip t
            where t.vehicle.id = :vehicleId and t.startTime between :from and :to
            """)
    List<TripReportRow> findReportRowsForVehicle(@Param("vehicleId") Long vehicleId, @Param("from") LocalDateTime from,
                                                 @Param("to") LocalDateTime to);

    /** Trips keep their data when the device is deleted (PHP foreign key ON DELETE SET NULL). */
    @Modifying
    @Query("update VehicleTrip t set t.trackingDevice = null where t.trackingDevice.id = :deviceId")
    int detachTrackingDevice(@Param("deviceId") Long deviceId);
}
