package com.famari.tracking.service.device;

import com.famari.common.dto.LookupDto;
import com.famari.tracking.dto.device.TrackingDeviceRequestDto;
import com.famari.tracking.dto.device.TrackingDeviceResponseDto;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * GPS tracking devices (PHP VehicleTrackingController devices / storeDevice / updateDevice / destroyDevice).
 */
public interface TrackingDeviceService {

    Page<TrackingDeviceResponseDto> search(String search, TrackingDeviceStatus status, String deviceType, Long vehicleId,
                                           Pageable pageable);

    List<LookupDto> lookup(TrackingDeviceStatus status, Long vehicleId);

    /** Vehicles without a tracking device (PHP Vehicle::whereDoesntHave('trackingDevice')). */
    List<LookupDto> unassignedVehicles();

    TrackingDeviceResponseDto getById(Long id);

    /** Device id must be unique; a vehicle can carry only one device. */
    TrackingDeviceResponseDto create(TrackingDeviceRequestDto request);

    TrackingDeviceResponseDto update(Long id, TrackingDeviceRequestDto request);

    /** Also deletes the device's GPS history and fuel sensors, and unlinks its trips (PHP foreign keys). */
    void delete(Long id);
}
