package com.famari.inventory.enums.item;

/**
 * Stock situation of an item, computed from its quantities (PHP InventoryItem::getStockStatusAttribute).
 * Checked in this order: OUT_OF_STOCK (quantity &lt;= 0), LOW_STOCK (quantity &lt;= minimum),
 * OVERSTOCK (a maximum is set and quantity &gt;= maximum), otherwise IN_STOCK (PHP "normal").
 */
public enum StockLevel {
    OUT_OF_STOCK,
    LOW_STOCK,
    IN_STOCK,
    OVERSTOCK;

    public static StockLevel of(Integer quantity, Integer minimum, Integer maximum) {
        int qty = quantity == null ? 0 : quantity;
        int min = minimum == null ? 0 : minimum;
        if (qty <= 0) {
            return OUT_OF_STOCK;
        }
        if (qty <= min) {
            return LOW_STOCK;
        }
        if (maximum != null && qty >= maximum) {
            return OVERSTOCK;
        }
        return IN_STOCK;
    }
}
