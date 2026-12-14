package com.famari.fuel.dto.record;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelRecordResponseDto {

    private Long id;
    private Long vehicleId;
    private String vehicleRegistrationNumber;
    /** "Make Model". */
    private String vehicleName;
    private Long driverId;
    private String driverName;
    /** petrol or diesel. */
    private String fuelType;
    private LocalDate fuelDate;
    private Integer liters;
    /** Whole TZS. */
    private Integer pricePerLiter;
    /** Whole TZS (liters x price per liter). */
    private Integer totalCost;
    private Integer odometerReading;
    private String fuelStation;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
