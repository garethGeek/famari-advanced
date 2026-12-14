package com.famari.inventory.entity.item;

import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.supplier.Supplier;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "inventory_items" (ported from the PHP/MySQL schema).
 * <p>
 * maximum_stock_level and supplier_id are not in the MySQL dump, but the PHP model (fillable,
 * supplier() relation, stock_status accessor) and the PHP seeder use them, so they were added.
 * status keeps the PHP lower-case values (active, inactive, discontinued), see InventoryItemStatus.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "inventory_items",
    indexes = {
        @Index(name = "inventory_items_supplier_id_foreign", columnList = "supplier_id")
    })
public class InventoryItem extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "sku", nullable = false, unique = true, length = 255)
    private String sku;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "category", length = 255)
    private String category;

    @Column(name = "quantity_in_stock", nullable = false)
    private Integer quantityInStock = 0;

    @Column(name = "minimum_stock_level", nullable = false)
    private Integer minimumStockLevel = 0;

    @Column(name = "maximum_stock_level")
    private Integer maximumStockLevel;

    @Column(name = "unit_price", precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "unit_of_measure", length = 255)
    private String unitOfMeasure;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "status", nullable = false, length = 255)
    private String status = "active";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
}
