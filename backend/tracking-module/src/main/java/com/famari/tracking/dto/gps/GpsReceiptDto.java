package com.famari.tracking.dto.gps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Acknowledgement returned to a device after its GPS message was stored.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GpsReceiptDto {

    private Long gpsDataId;
    private String deviceId;
    private Long vehicleId;
    private LocalDateTime gpsTime;
    private LocalDateTime receivedAt;
    /** Number of fuel sensors whose level was updated from this message. */
    private int fuelSensorsUpdated;
}
