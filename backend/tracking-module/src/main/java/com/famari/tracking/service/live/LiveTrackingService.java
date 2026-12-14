package com.famari.tracking.service.live;

import com.famari.tracking.dto.live.LivePositionDto;

import java.util.List;

/**
 * Live positions (PHP VehicleTrackingController@liveTracking and @getLivePositions).
 */
public interface LiveTrackingService {

    /**
     * Latest position of each device.
     *
     * @param onlineOnly only devices that communicated within the online window (PHP default)
     * @param vehicleId  only the device of this vehicle (optional)
     */
    List<LivePositionDto> positions(boolean onlineOnly, Long vehicleId);
}
