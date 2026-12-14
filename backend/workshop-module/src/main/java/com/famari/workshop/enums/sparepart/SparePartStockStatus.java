package com.famari.workshop.enums.sparepart;

/**
 * Stock level of a spare part (PHP SparePart::getStockStatusAttribute; computed, not stored).
 */
public enum SparePartStockStatus {
    /** More than the minimum stock. */
    IN_STOCK,
    /** Above zero but at or below the minimum stock. */
    LOW_STOCK,
    /** Zero (or less). */
    OUT_OF_STOCK;

    public static SparePartStockStatus of(Integer stockQuantity, Integer minimumStock) {
        int stock = stockQuantity == null ? 0 : stockQuantity;
        int minimum = minimumStock == null ? 0 : minimumStock;
        if (stock <= 0) {
            return OUT_OF_STOCK;
        }
        return stock <= minimum ? LOW_STOCK : IN_STOCK;
    }
}
