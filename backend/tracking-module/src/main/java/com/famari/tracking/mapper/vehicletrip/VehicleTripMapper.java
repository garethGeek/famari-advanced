package com.famari.tracking.mapper.vehicletrip;

import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.tracking.dto.vehicletrip.VehicleTripResponseDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.vehicletrip.VehicleTrip;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * VehicleTrip entity -> DTO. Call inside a transaction (vehicle, driver and device are lazy).
 */
@Component
public class VehicleTripMapper {

    public VehicleTripResponseDto toDto(VehicleTrip trip) {
        Vehicle vehicle = trip.getVehicle();
        Employee driver = trip.getDriver();
        TrackingDevice device = trip.getTrackingDevice();
        return VehicleTripResponseDto.builder()
                .id(trip.getId())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleName(TrackingDeviceMapper.vehicleName(vehicle))
                .driverId(driver == null ? null : driver.getId())
                .driverName(driverName(driver))
                .trackingDeviceId(device == null ? null : device.getId())
                .deviceId(device == null ? null : device.getDeviceId())
                .startTime(trip.getStartTime())
                .endTime(trip.getEndTime())
                .startLatitude(trip.getStartLatitude())
                .startLongitude(trip.getStartLongitude())
                .startAddress(trip.getStartAddress())
                .endLatitude(trip.getEndLatitude())
                .endLongitude(trip.getEndLongitude())
                .endAddress(trip.getEndAddress())
                .distanceKm(trip.getDistanceKm())
                .durationMinutes(durationMinutes(trip))
                .inProgress(trip.getEndTime() == null)
                .maxSpeed(trip.getMaxSpeed())
                .avgSpeed(trip.getAvgSpeed())
                .fuelStart(trip.getFuelStart())
                .fuelEnd(trip.getFuelEnd())
                .fuelConsumed(trip.getFuelConsumed())
                .fuelEfficiency(trip.getFuelEfficiency() != null
                        ? trip.getFuelEfficiency()
                        : fuelEfficiency(trip.getDistanceKm(), trip.getFuelConsumed()))
                .idleTimeMinutes(trip.getIdleTimeMinutes())
                .engineHours(trip.getEngineHours())
                .status(trip.getStatus())
                .notes(trip.getNotes())
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }

    /** PHP VehicleTrip::calculateFuelEfficiency: distance / fuel rounded to 2 decimals, null when not computable. */
    public static BigDecimal fuelEfficiency(BigDecimal distanceKm, BigDecimal fuelConsumed) {
        if (distanceKm == null || fuelConsumed == null || distanceKm.signum() <= 0 || fuelConsumed.signum() <= 0) {
            return null;
        }
        return distanceKm.divide(fuelConsumed, 2, RoundingMode.HALF_UP);
    }

    /** End - start in minutes; a trip without end time counts until now (PHP trips/show). */
    public static long durationMinutes(VehicleTrip trip) {
        if (trip.getStartTime() == null) {
            return 0;
        }
        LocalDateTime end = trip.getEndTime() != null ? trip.getEndTime() : LocalDateTime.now();
        return Math.max(0, Duration.between(trip.getStartTime(), end).toMinutes());
    }

    public static String driverName(Employee driver) {
        if (driver == null) {
            return null;
        }
        String first = driver.getFirstName() == null ? "" : driver.getFirstName();
        String last = driver.getLastName() == null ? "" : driver.getLastName();
        return (first + " " + last).trim();
    }
}
