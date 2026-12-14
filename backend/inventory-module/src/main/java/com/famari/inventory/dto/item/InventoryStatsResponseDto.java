package com.famari.inventory.dto.item;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Stat cards of the items screen (same figures as the PHP dashboard inventory block).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryStatsResponseDto {

    private long totalItems;
    private long activeItems;
    /** Items at or below their minimum stock level (PHP scopeLowStock, includes out-of-stock items). */
    private long lowStockItems;
    private long outOfStockItems;
    /** Sum of quantity x unit price. */
    private BigDecimal totalStockValue;
}
