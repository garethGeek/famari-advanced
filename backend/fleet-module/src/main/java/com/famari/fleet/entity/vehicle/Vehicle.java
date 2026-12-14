package com.famari.fleet.entity.vehicle;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "vehicles" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "vehicles")
public class Vehicle extends BaseEntity {

    @Column(name = "make", nullable = false, length = 255)
    private String make;

    @Column(name = "model", nullable = false, length = 255)
    private String model;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "registration_number", nullable = false, unique = true, length = 255)
    private String registrationNumber;

    @Column(name = "chassis_number", nullable = false, unique = true, length = 255)
    private String chassisNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false, length = 50)
    private VehicleFuelType fuelType;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private VehicleType type;

    @Column(name = "capacity", precision = 8, scale = 2)
    private BigDecimal capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private VehicleStatus status = VehicleStatus.AVAILABLE;

    @Column(name = "current_mileage", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentMileage = new BigDecimal("0.00");

    @Column(name = "color", length = 255)
    private String color;

    @Column(name = "engine_number", length = 255)
    private String engineNumber;

    @Column(name = "purchase_price", precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "insurance_provider", length = 255)
    private String insuranceProvider;

    @Column(name = "insurance_policy_number", length = 255)
    private String insurancePolicyNumber;

    @Column(name = "insurance_expiry")
    private LocalDate insuranceExpiry;

    @Column(name = "registration_expiry")
    private LocalDate registrationExpiry;

    @Column(name = "fitness_expiry")
    private LocalDate fitnessExpiry;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
