package com.famari.workshop.entity.maintenance;

import com.famari.common.entity.BaseEntity;
import com.famari.fleet.entity.vehicle.Vehicle;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "maintenance_records" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "maintenance_records",
    indexes = {
        @Index(name = "maintenance_records_vehicle_id_foreign", columnList = "vehicle_id")
    })
public class MaintenanceRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "type", nullable = false, length = 255)
    private String type;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "service_date", nullable = false)
    private LocalDate serviceDate;

    @Column(name = "cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(name = "service_provider", length = 255)
    private String serviceProvider;

    @Column(name = "mileage")
    private Integer mileage;

    @Column(name = "next_service_date")
    private LocalDate nextServiceDate;
}
