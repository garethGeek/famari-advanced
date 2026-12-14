package com.famari.trip.entity.trip;

import com.famari.common.entity.BaseEntity;
import com.famari.customer.entity.customer.Customer;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.trip.enums.trip.TripStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "trips" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "trips",
    indexes = {
        @Index(name = "trips_vehicle_id_foreign", columnList = "vehicle_id"),
        @Index(name = "trips_driver_id_foreign", columnList = "driver_id"),
        @Index(name = "trips_customer_id_foreign", columnList = "customer_id")
    })
public class Trip extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "origin", nullable = false, length = 255)
    private String origin;

    @Column(name = "destination", nullable = false, length = 255)
    private String destination;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "arrival_time")
    private LocalDateTime arrivalTime;

    @Column(name = "distance", precision = 8, scale = 2)
    private BigDecimal distance;

    @Column(name = "fuel_cost", precision = 10, scale = 2)
    private BigDecimal fuelCost;

    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost;

    /**
     * Cargo weight in kg. Not in the PHP schema: PHP appended "(Weight: X kg)" to notes on every edit.
     * Added so the weight is stored once and the notes keep only the cargo description.
     */
    @Column(name = "cargo_weight", precision = 10, scale = 2)
    private BigDecimal cargoWeight;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private TripStatus status = TripStatus.SCHEDULED;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
