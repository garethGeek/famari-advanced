package com.famari.dashboard.dto.dashboard;

import com.famari.dashboard.enums.dashboard.InventorySource;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Warehouse stock (PHP stats: total_inventory_items, low_stock_items, out_of_stock_items, spare_parts_value).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryStatsDto {

    private InventorySource source;
    private long totalItems;
    /** Quantity at or below the minimum level. */
    private long lowStockItems;
    /** Quantity zero or below. */
    private long outOfStockItems;
    /** Sum of quantity x unit price (spare parts: unit cost). */
    private BigDecimal stockValue;
}
