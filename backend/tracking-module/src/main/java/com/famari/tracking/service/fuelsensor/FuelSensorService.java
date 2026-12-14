package com.famari.tracking.service.fuelsensor;

import com.famari.tracking.dto.fuelsensor.FuelSensorRequestDto;
import com.famari.tracking.dto.fuelsensor.FuelSensorResponseDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Fuel level sensors (PHP VehicleTrackingController fuelSensors / storeFuelSensor / updateFuelSensor /
 * destroyFuelSensor and the FuelSensor model conversions).
 */
public interface FuelSensorService {

    Page<FuelSensorResponseDto> search(String search, Long vehicleId, FuelSensorStatus status, String sensorType,
                                       Pageable pageable);

    FuelSensorResponseDto getById(Long id);

    /** Sensor id must be unique and the minimum voltage lower than the maximum. */
    FuelSensorResponseDto create(FuelSensorRequestDto request);

    FuelSensorResponseDto update(Long id, FuelSensorRequestDto request);

    void delete(Long id);

    /**
     * Updates the active sensors wired to a device from one GPS message (PHP FuelSensor::updateFuelLevel):
     * a sensor whose input number is in analogInputs converts that voltage; a sensor without input number
     * takes the reported fuel level (percent) directly.
     *
     * @return the level (percent) of the first sensor updated, or null when none was updated
     */
    FuelLevelUpdate updateFromDevice(TrackingDevice device, Map<String, BigDecimal> analogInputs, BigDecimal reportedLevel);

    /**
     * @param sensorsUpdated number of sensors updated
     * @param firstLevel     level (percent) of the first updated sensor, null when none
     */
    record FuelLevelUpdate(int sensorsUpdated, BigDecimal firstLevel) {
    }
}
