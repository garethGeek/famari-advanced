package com.famari.workshop.dto.sparepart;

import com.famari.workshop.enums.sparepart.SparePartStatus;
import com.famari.workshop.enums.sparepart.SparePartStockStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Spare part with its computed stock status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SparePartResponseDto {

    private Long id;
    private String partNumber;
    private String name;
    private String description;
    private String category;
    private String brand;
    private String modelCompatibility;
    private BigDecimal unitCost;
    private Integer stockQuantity;
    private Integer minimumStock;
    private String supplier;
    private String location;
    private SparePartStatus status;
    private String unit;
    private Integer warrantyPeriod;
    private boolean critical;
    private SparePartStockStatus stockStatus;
    private boolean lowStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
