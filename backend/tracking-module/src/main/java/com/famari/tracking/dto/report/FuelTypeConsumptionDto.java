package com.famari.tracking.dto.report;

import com.famari.fleet.enums.vehicle.VehicleFuelType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Fuel consumed per fuel type (vehicles with a fuel sensor).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelTypeConsumptionDto {

    private VehicleFuelType fuelType;
    private BigDecimal consumption;
}
