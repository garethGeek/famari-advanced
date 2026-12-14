package com.famari.inventory.enums.item;

import java.util.Locale;

/**
 * Status of an inventory item. inventory_items.status is a plain string column (PHP migration
 * 2026_07_03_000000_add_status_to_inventory_items_table), stored lower-case as in the PHP data
 * ("active", "inactive", "discontinued") so the workshop module can keep filtering on "active".
 */
public enum InventoryItemStatus {
    ACTIVE,
    INACTIVE,
    DISCONTINUED;

    /** Value stored in the database. */
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Stored value (any case) to enum; null/blank means the column default ACTIVE, unknown values give null. */
    public static InventoryItemStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return ACTIVE;
        }
        for (InventoryItemStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return null;
    }
}
