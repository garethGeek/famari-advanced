package com.famari.inventory.dto.item;

import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemResponseDto {

    private Long id;
    /** "Item Code" in the screens. */
    private String sku;
    private String name;
    private String description;
    private String category;
    private Integer quantityInStock;
    private Integer minimumStockLevel;
    private Integer maximumStockLevel;
    private BigDecimal unitPrice;
    private String unitOfMeasure;
    private String location;
    private InventoryItemStatus status;
    /** Computed: OUT_OF_STOCK, LOW_STOCK, IN_STOCK or OVERSTOCK. */
    private StockLevel stockLevel;
    /** quantityInStock x unitPrice. */
    private BigDecimal stockValue;
    private Long supplierId;
    private String supplierName;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
