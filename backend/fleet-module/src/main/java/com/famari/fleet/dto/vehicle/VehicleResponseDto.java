package com.famari.fleet.dto.vehicle;

import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponseDto {

    private Long id;
    private String make;
    private String model;
    private Integer year;
    /** "Make Model (Year)" (PHP Vehicle::getFullNameAttribute). */
    private String fullName;
    private String registrationNumber;
    private String chassisNumber;
    private VehicleFuelType fuelType;
    private VehicleType type;
    private BigDecimal capacity;
    private VehicleStatus status;
    private BigDecimal currentMileage;
    private String color;
    private String engineNumber;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private String insuranceProvider;
    private String insurancePolicyNumber;
    private LocalDate insuranceExpiry;
    private LocalDate registrationExpiry;
    private LocalDate fitnessExpiry;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** Only on GET /{id}. */
    private VehicleStatisticsDto statistics;
}
