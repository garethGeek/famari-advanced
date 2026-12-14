package com.famari.tracking.mapper.device;

import com.famari.common.dto.LookupDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.config.TrackingProperties;
import com.famari.tracking.dto.dashboard.OnlineDeviceDto;
import com.famari.tracking.dto.dashboard.VehicleTrackingStatusDto;
import com.famari.tracking.dto.device.TrackingDeviceResponseDto;
import com.famari.tracking.dto.live.LivePositionDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.entity.gps.GpsData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * TrackingDevice entity -> DTOs. Call inside a transaction (vehicle is lazy).
 */
@Component
@RequiredArgsConstructor
public class TrackingDeviceMapper {

    private final TrackingProperties properties;

    /** Start of the online window: devices that communicated at or after this time are online. */
    public LocalDateTime onlineCutoff() {
        return LocalDateTime.now().minusMinutes(properties.getOnlineWindowMinutes());
    }

    /** PHP TrackingDevice::getIsOnlineAttribute: communicated within the last 10 minutes. */
    public boolean isOnline(TrackingDevice device) {
        return device.getLastCommunication() != null && !device.getLastCommunication().isBefore(onlineCutoff());
    }

    public TrackingDeviceResponseDto toDto(TrackingDevice device) {
        Vehicle vehicle = device.getVehicle();
        return TrackingDeviceResponseDto.builder()
                .id(device.getId())
                .deviceId(device.getDeviceId())
                .deviceType(device.getDeviceType())
                .deviceModel(device.getDeviceModel())
                .simCardNumber(device.getSimCardNumber())
                .phoneNumber(device.getPhoneNumber())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleName(vehicleName(vehicle))
                .status(device.getStatus())
                .configuration(device.getConfiguration())
                .lastCommunication(device.getLastCommunication())
                .lastLatitude(device.getLastLatitude())
                .lastLongitude(device.getLastLongitude())
                .lastSpeed(device.getLastSpeed())
                .lastAddress(device.getLastAddress())
                .online(isOnline(device))
                .notes(device.getNotes())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }

    /** Dropdown item: name "IMEI - REG" (or "IMEI (unassigned)"), code = device id. */
    public LookupDto toLookup(TrackingDevice device) {
        Vehicle vehicle = device.getVehicle();
        String name = vehicle == null
                ? device.getDeviceId() + " (unassigned)"
                : device.getDeviceId() + " - " + vehicle.getRegistrationNumber();
        return new LookupDto(device.getId(), name, device.getDeviceId());
    }

    public OnlineDeviceDto toOnlineDevice(TrackingDevice device) {
        Vehicle vehicle = device.getVehicle();
        return OnlineDeviceDto.builder()
                .id(device.getId())
                .deviceId(device.getDeviceId())
                .deviceType(device.getDeviceType())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .lastCommunication(device.getLastCommunication())
                .lastSpeed(device.getLastSpeed())
                .lastAddress(device.getLastAddress())
                .build();
    }

    /**
     * Latest position: values of the latest GPS record, falling back to the device's last stored values
     * (PHP getLivePositions).
     *
     * @param latest latest GPS record of the device, may be null
     * @param sensor first fuel sensor of the vehicle, may be null
     */
    public LivePositionDto toLivePosition(TrackingDevice device, GpsData latest, FuelSensor sensor) {
        Vehicle vehicle = device.getVehicle();
        return LivePositionDto.builder()
                .trackingDeviceId(device.getId())
                .deviceId(device.getDeviceId())
                .deviceType(device.getDeviceType())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .registrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .make(vehicle == null ? null : vehicle.getMake())
                .model(vehicle == null ? null : vehicle.getModel())
                .latitude(latest != null ? latest.getLatitude() : device.getLastLatitude())
                .longitude(latest != null ? latest.getLongitude() : device.getLastLongitude())
                .speed(latest != null ? latest.getSpeed() : device.getLastSpeed())
                .heading(latest != null && latest.getHeading() != null ? latest.getHeading() : 0)
                .address(latest != null && latest.getAddress() != null ? latest.getAddress() : device.getLastAddress())
                .gpsTime(latest == null ? null : latest.getGpsTime())
                .lastUpdate(device.getLastCommunication())
                .online(isOnline(device))
                .ignition(latest == null ? null : latest.getIgnition())
                .fuelLevel(latest == null ? null : latest.getFuelLevel())
                .sensorFuelLevel(sensor == null ? null : sensor.getCurrentLevel())
                .build();
    }

    /**
     * Dashboard row of a vehicle.
     *
     * @param device tracking device of the vehicle, may be null
     * @param sensor first fuel sensor of the vehicle, may be null
     */
    public VehicleTrackingStatusDto toVehicleStatus(Vehicle vehicle, TrackingDevice device, FuelSensor sensor, boolean hasSensor) {
        return VehicleTrackingStatusDto.builder()
                .vehicleId(vehicle.getId())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .registrationNumber(vehicle.getRegistrationNumber())
                .trackingDeviceId(device == null ? null : device.getId())
                .deviceId(device == null ? null : device.getDeviceId())
                .deviceType(device == null ? null : device.getDeviceType())
                .deviceStatus(device == null ? null : device.getStatus())
                .online(device != null && isOnline(device))
                .lastCommunication(device == null ? null : device.getLastCommunication())
                .lastAddress(device == null ? null : device.getLastAddress())
                .lastLatitude(device == null ? null : device.getLastLatitude())
                .lastLongitude(device == null ? null : device.getLastLongitude())
                .lastSpeed(device == null ? null : device.getLastSpeed())
                .hasFuelSensor(hasSensor)
                .fuelLevel(sensor == null ? null : sensor.getCurrentLevel())
                .build();
    }

    public static String vehicleName(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return (nullToEmpty(vehicle.getMake()) + " " + nullToEmpty(vehicle.getModel())).trim();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
