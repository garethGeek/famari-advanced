package com.famari.fuel.dto.station;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelStationResponseDto {

    private Long id;
    private String name;
    private String brand;
    private String address;
    private String city;
    private String state;
    private String postalCode;
    /** "address, city[, state][ postal code]" (PHP FuelStation::getFullAddressAttribute). */
    private String fullAddress;
    private String phone;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private boolean active;
    private BigDecimal currentDieselPrice;
    private BigDecimal currentPetrolPrice;
    private List<String> services;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
