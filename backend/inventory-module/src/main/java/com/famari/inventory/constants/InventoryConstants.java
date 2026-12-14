package com.famari.inventory.constants;

import java.time.ZoneId;

/**
 * Constants of the inventory module.
 */
public final class InventoryConstants {

    private InventoryConstants() {
    }

    /** Business time zone, used to decide what "today" is for movement dates. */
    public static final ZoneId ZONE = ZoneId.of("Africa/Dar_es_Salaam");

    /** Largest quantity accepted in one movement or item form. */
    public static final int MAX_QUANTITY = 10_000_000;

    /** Reference written on the IN movement created for the opening stock of a new item. */
    public static final String OPENING_STOCK_REFERENCE = "OPENING-STOCK";

    /** Reference written on the ADJUSTMENT created when the quantity is changed in the item form. */
    public static final String ITEM_FORM_REFERENCE = "ITEM-FORM";

    // Audit actions
    public static final String AUDIT_ITEM_CREATED = "inventory.item_created";
    public static final String AUDIT_ITEM_UPDATED = "inventory.item_updated";
    public static final String AUDIT_ITEM_DELETED = "inventory.item_deleted";
    public static final String AUDIT_SUPPLIER_CREATED = "inventory.supplier_created";
    public static final String AUDIT_SUPPLIER_UPDATED = "inventory.supplier_updated";
    public static final String AUDIT_SUPPLIER_DELETED = "inventory.supplier_deleted";
    /** Followed by the movement type: inventory.stock_in, inventory.stock_out, inventory.stock_adjustment. */
    public static final String AUDIT_STOCK_PREFIX = "inventory.stock_";
}
