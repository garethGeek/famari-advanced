package com.famari.workshop.entity.requisition;

import com.famari.common.entity.BaseEntity;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.workshop.enums.requisition.RequisitionListItemStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "requisition_list_items" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "requisition_list_items",
    indexes = {
        @Index(name = "requisition_list_items_inventory_item_id_foreign", columnList = "inventory_item_id"),
        @Index(name = "requisition_list_items_requisition_list_id_index", columnList = "requisition_list_id"),
        @Index(name = "requisition_list_items_status_index", columnList = "status")
    })
public class RequisitionListItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requisition_list_id", nullable = false)
    private RequisitionList requisitionList;

    @Column(name = "item_name", nullable = false, length = 255)
    private String itemName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "item_type", nullable = false, length = 255)
    private String itemType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id")
    private InventoryItem inventoryItem;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit", nullable = false, length = 255)
    private String unit;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private RequisitionListItemStatus status = RequisitionListItemStatus.PENDING;
}
