package com.famari.inventory.dto.movement;

import com.famari.inventory.enums.movement.StockMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementResponseDto {

    private Long id;
    /** Movement date (created_at date for rows recorded before the column existed). */
    private LocalDate movementDate;
    private StockMovementType type;
    /** As stored: positive for IN/OUT, signed for ADJUSTMENT. */
    private Integer quantity;
    /** Effect on the stock: +quantity for IN, -quantity for OUT, the signed value for ADJUSTMENT. */
    private Integer quantityChange;
    private String reference;
    private String notes;
    private BigDecimal unitCost;
    /** unitCost x |quantity|, null when no unit cost was given. */
    private BigDecimal totalCost;

    private Long inventoryItemId;
    private String itemName;
    private String itemSku;
    private String unitOfMeasure;
    /** The item's stock now (after this movement when the movement was just recorded). */
    private Integer currentStock;
    private Integer minimumStockLevel;
    /** True when the item's stock is now at or below its minimum level. */
    private boolean lowStock;

    /** Email of the user who recorded it. */
    private String createdBy;
    private LocalDateTime createdAt;
}
