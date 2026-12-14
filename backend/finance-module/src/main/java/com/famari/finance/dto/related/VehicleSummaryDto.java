package com.famari.finance.dto.related;

import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Vehicle linked to an expense ("Vehicle Information" panel of the PHP expense page).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleSummaryDto {

    private Long id;
    /** "Toyota Hilux - T123 ABC". */
    private String label;
    private String make;
    private String model;
    private String registrationNumber;
    private Integer year;
    private VehicleType type;
    private VehicleStatus status;
    private BigDecimal currentMileage;
}
