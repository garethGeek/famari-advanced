package com.famari.workshop.entity.purchaseorder;

import com.famari.common.entity.BaseEntity;
import com.famari.workshop.entity.sparepart.SparePart;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "purchase_order_spare_parts" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "purchase_order_spare_parts",
    indexes = {
        @Index(name = "purchase_order_spare_parts_purchase_order_id_foreign", columnList = "purchase_order_id"),
        @Index(name = "purchase_order_spare_parts_spare_part_id_foreign", columnList = "spare_part_id")
    })
public class PurchaseOrderSparePart extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spare_part_id", nullable = false)
    private SparePart sparePart;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 8, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
}
