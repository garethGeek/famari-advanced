package com.famari.dashboard.repository.dashboard;

import com.famari.tracking.enums.device.TrackingDeviceStatus;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * GPS tracking aggregates for the dashboard (entities TrackingDevice, FuelSensor, VehicleTrip).
 */
@Repository
public class TrackingStatsRepository extends AggregateQuerySupport {

    public long countDevices() {
        return count("select count(d) from TrackingDevice d");
    }

    /** Active devices whose last communication is at or after {@code since}. */
    public long countOnlineDevices(LocalDateTime since) {
        return count("""
                select count(d) from TrackingDevice d
                where d.status = :active and d.lastCommunication >= :since
                """, Map.of("active", TrackingDeviceStatus.ACTIVE, "since", since));
    }

    /** Vehicles that have at least one tracking device (PHP Vehicle::whereHas('trackingDevice')). */
    public long countTrackedVehicles() {
        return count("select count(distinct d.vehicle.id) from TrackingDevice d where d.vehicle is not null");
    }

    public long countFuelSensors(FuelSensorStatus status) {
        return count("select count(s) from FuelSensor s where s.status = :status", Map.of("status", status));
    }

    public long countVehicleTrips(VehicleTripStatus status) {
        return count("select count(t) from VehicleTrip t where t.status = :status", Map.of("status", status));
    }
}
