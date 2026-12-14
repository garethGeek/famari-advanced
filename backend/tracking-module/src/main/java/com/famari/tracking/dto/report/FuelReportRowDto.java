package com.famari.tracking.dto.report;

import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.tracking.enums.report.FuelLevelStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One fuel sensor in the fuel report, with its vehicle's consumption over the period.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelReportRowDto {

    private Long fuelSensorId;
    private String sensorId;
    private Long vehicleId;
    /** "Make Model". */
    private String vehicleName;
    private String registrationNumber;
    private VehicleFuelType fuelType;
    private BigDecimal tankCapacity;
    /** Litres in the tank at the last reading (null when never read). */
    private BigDecimal currentLiters;
    /** Percent of the tank at the last reading (null when never read). */
    private BigDecimal currentPercent;
    private LocalDateTime lastReading;
    /** Litres consumed by the vehicle's trips in the period. */
    private BigDecimal fuelConsumed;
    /** Kilometres of the vehicle's trips in the period. */
    private BigDecimal distance;
    /** km/L. */
    private BigDecimal efficiency;
    /** fuelConsumed x price per litre of the vehicle's fuel type. */
    private BigDecimal costEstimate;
    private FuelLevelStatus levelStatus;
}
