package com.famari.tracking.dto.fuelsensor;

import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Create / update a fuel sensor (PHP storeFuelSensor / updateFuelSensor validation).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelSensorRequestDto {

    @NotNull
    @Positive
    private Long vehicleId;

    /** Tracking device the sensor is wired to (optional). */
    @Positive
    private Long trackingDeviceId;

    @NotBlank
    @Size(max = 255)
    private String sensorId;

    @NotBlank
    @Pattern(regexp = TrackingConstants.SENSOR_TYPE_PATTERN, message = TrackingConstants.SENSOR_TYPE_MESSAGE)
    private String sensorType;

    /** Analog input number on the device. */
    @Min(1)
    @Max(255)
    private Integer inputNumber;

    /** Litres. */
    @NotNull
    @DecimalMin("1")
    @DecimalMax("999999.99")
    private BigDecimal tankCapacity;

    /** Sensor voltage when the tank is empty. Must be lower than maxVoltage. */
    @NotNull
    @DecimalMin("0")
    @DecimalMax("99.999")
    private BigDecimal minVoltage;

    /** Sensor voltage when the tank is full. */
    @NotNull
    @DecimalMin("0")
    @DecimalMax("99.999")
    private BigDecimal maxVoltage;

    /** Defaults to ACTIVE. */
    private FuelSensorStatus status;

    /** Optional voltage -> level table for non-linear tanks; empty means linear between min and max voltage. */
    @Valid
    @Size(max = 200)
    private List<@NotNull @Valid CalibrationPointDto> calibrationTable;

    @Size(max = 5000)
    private String notes;
}
