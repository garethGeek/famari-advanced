package com.famari.tracking.dto.fuelsensor;

import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A fuel sensor with its vehicle, device and last reading.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelSensorResponseDto {

    private Long id;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    /** "Make Model". */
    private String vehicleName;
    private Long trackingDeviceId;
    private String deviceId;
    private String sensorId;
    private String sensorType;
    private Integer inputNumber;
    private BigDecimal tankCapacity;
    private BigDecimal minVoltage;
    private BigDecimal maxVoltage;
    private List<CalibrationPointDto> calibrationTable;
    /** Percent. */
    private BigDecimal currentLevel;
    private BigDecimal currentLiters;
    private LocalDateTime lastReading;
    private FuelSensorStatus status;
    /** Status CALIBRATION_NEEDED or no calibration table (PHP needsCalibration()). */
    private boolean needsCalibration;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
