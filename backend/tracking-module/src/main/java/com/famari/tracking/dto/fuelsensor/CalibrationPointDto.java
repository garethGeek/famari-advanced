package com.famari.tracking.dto.fuelsensor;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * One point of a fuel sensor calibration table: at this voltage the tank is this full (percent).
 * Stored in fuel_sensors.calibration_table as [{"voltage": 0.5, "fuel_level": 0}, ...] (PHP format).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalibrationPointDto {

    @NotNull
    @DecimalMin("0")
    @DecimalMax("99.999")
    private BigDecimal voltage;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    @JsonAlias("fuel_level")
    private BigDecimal fuelLevel;
}
