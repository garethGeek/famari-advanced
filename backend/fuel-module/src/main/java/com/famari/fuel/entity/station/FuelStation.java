package com.famari.fuel.entity.station;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "fuel_stations" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "fuel_stations")
public class FuelStation extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "brand", length = 255)
    private String brand;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "city", nullable = false, length = 255)
    private String city;

    @Column(name = "state", length = 255)
    private String state;

    @Column(name = "postal_code", length = 255)
    private String postalCode;

    @Column(name = "phone", length = 255)
    private String phone;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "current_diesel_price", precision = 8, scale = 3)
    private BigDecimal currentDieselPrice;

    @Column(name = "current_petrol_price", precision = 8, scale = 3)
    private BigDecimal currentPetrolPrice;

    @Column(name = "services", columnDefinition = "TEXT")
    private String services;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
