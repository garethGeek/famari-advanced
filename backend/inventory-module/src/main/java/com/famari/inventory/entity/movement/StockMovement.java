package com.famari.inventory.entity.movement;

import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.enums.movement.StockMovementType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "stock_movements" (ported from the PHP/MySQL schema).
 * <p>
 * quantity: always positive for IN and OUT; the signed change for ADJUSTMENT.
 * movement_date is not in the MySQL dump, but the PHP form (required "date" field) and model
 * (movement_date cast) use it, so it was added. Older rows without it fall back to created_at.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "stock_movements",
    indexes = {
        @Index(name = "stock_movements_inventory_item_id_foreign", columnList = "inventory_item_id"),
        @Index(name = "stock_movements_movement_date_index", columnList = "movement_date")
    })
public class StockMovement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    private InventoryItem inventoryItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private StockMovementType type;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "reference", length = 255)
    private String reference;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "unit_cost", precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "movement_date")
    private LocalDate movementDate;
}
