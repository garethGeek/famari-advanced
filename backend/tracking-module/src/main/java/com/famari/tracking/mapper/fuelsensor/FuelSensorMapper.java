package com.famari.tracking.mapper.fuelsensor;

import com.famari.common.exception.BadRequestException;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.dto.fuelsensor.CalibrationPointDto;
import com.famari.tracking.dto.fuelsensor.FuelSensorResponseDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * FuelSensor entity -> DTO, and the calibration table JSON (PHP format [{"voltage":..,"fuel_level":..}]).
 */
@Slf4j
@Component
public class FuelSensorMapper {

    private static final TypeReference<List<CalibrationPointDto>> CALIBRATION_TYPE = new TypeReference<>() {
    };

    public FuelSensorResponseDto toDto(FuelSensor sensor) {
        Vehicle vehicle = sensor.getVehicle();
        TrackingDevice device = sensor.getTrackingDevice();
        List<CalibrationPointDto> calibration = calibration(sensor);
        return FuelSensorResponseDto.builder()
                .id(sensor.getId())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleName(TrackingDeviceMapper.vehicleName(vehicle))
                .trackingDeviceId(device == null ? null : device.getId())
                .deviceId(device == null ? null : device.getDeviceId())
                .sensorId(sensor.getSensorId())
                .sensorType(sensor.getSensorType())
                .inputNumber(sensor.getInputNumber())
                .tankCapacity(sensor.getTankCapacity())
                .minVoltage(sensor.getMinVoltage())
                .maxVoltage(sensor.getMaxVoltage())
                .calibrationTable(calibration)
                .currentLevel(sensor.getCurrentLevel())
                .currentLiters(sensor.getCurrentLiters())
                .lastReading(sensor.getLastReading())
                .status(sensor.getStatus())
                .needsCalibration(sensor.getStatus() == FuelSensorStatus.CALIBRATION_NEEDED || calibration.isEmpty())
                .notes(sensor.getNotes())
                .createdAt(sensor.getCreatedAt())
                .updatedAt(sensor.getUpdatedAt())
                .build();
    }

    /** Stored calibration table; an empty list when there is none or it cannot be read. */
    public List<CalibrationPointDto> calibration(FuelSensor sensor) {
        if (StringUtil.isBlank(sensor.getCalibrationTable())) {
            return Collections.emptyList();
        }
        try {
            List<CalibrationPointDto> points = JsonUtil.fromJson(sensor.getCalibrationTable(), CALIBRATION_TYPE);
            if (points == null) {
                return Collections.emptyList();
            }
            return points.stream().filter(p -> p != null && p.getVoltage() != null && p.getFuelLevel() != null).toList();
        } catch (BadRequestException ex) {
            log.warn("Fuel sensor {} has an unreadable calibration table: {}", sensor.getId(), ex.getMessage());
            return Collections.emptyList();
        }
    }

    /** JSON text for fuel_sensors.calibration_table, or null for an empty table. */
    public String calibrationJson(List<CalibrationPointDto> points) {
        if (points == null || points.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> rows = points.stream()
                .<Map<String, Object>>map(p -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("voltage", p.getVoltage());
                    row.put("fuel_level", p.getFuelLevel());
                    return row;
                })
                .toList();
        return JsonUtil.toJson(rows);
    }
}
