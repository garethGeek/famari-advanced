package com.famari.tracking.service.gps;

import com.famari.tracking.dto.gps.GpsDataRequestDto;
import com.famari.tracking.dto.gps.GpsHistoryResponseDto;
import com.famari.tracking.dto.gps.GpsReceiptDto;

import java.time.LocalDateTime;

/**
 * GPS data ingestion from devices and GPS history.
 */
public interface GpsDataService {

    /**
     * Stores a GPS message from a device (PHP receiveGpsData). The device is identified by its device id
     * and must exist and be ACTIVE. Updates the device's last position and the fuel sensors wired to it.
     */
    GpsReceiptDto receive(GpsDataRequestDto request);

    /**
     * GPS points of a vehicle or a device between two times (oldest first), limited in range and size.
     * Give vehicleId or trackingDeviceId.
     */
    GpsHistoryResponseDto history(Long vehicleId, Long trackingDeviceId, LocalDateTime from, LocalDateTime to,
                                  boolean validOnly, Integer limit);
}
