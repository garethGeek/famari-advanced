package com.famari.fuel.entity.record;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "fuel_records" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fuel_records",
    indexes = {
        @Index(name = "fuel_records_vehicle_id_foreign", columnList = "vehicle_id"),
        @Index(name = "fuel_records_driver_id_foreign", columnList = "driver_id")
    })
public class FuelRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Column(name = "fuel_type", nullable = false, length = 20)
    private String fuelType = "diesel";

    @Column(name = "fuel_date", nullable = false)
    private LocalDate fuelDate;

    @Column(name = "liters", nullable = false)
    private Integer liters;

    @Column(name = "price_per_liter", nullable = false)
    private Integer pricePerLiter;

    @Column(name = "total_cost", nullable = false)
    private Integer totalCost;

    @Column(name = "odometer_reading")
    private Integer odometerReading;

    @Column(name = "fuel_station", length = 255)
    private String fuelStation;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
