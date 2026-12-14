package com.famari.inventory.mapper.movement;

import com.famari.common.util.MoneyUtil;
import com.famari.inventory.dto.movement.StockMovementResponseDto;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.entity.movement.StockMovement;
import com.famari.inventory.enums.movement.StockMovementType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * StockMovement entity -> DTO. Call inside a transaction (the item is lazy).
 */
@Component
public class StockMovementMapper {

    public StockMovementResponseDto toDto(StockMovement movement) {
        InventoryItem item = movement.getInventoryItem();
        int quantity = movement.getQuantity() == null ? 0 : movement.getQuantity();
        int stock = item.getQuantityInStock() == null ? 0 : item.getQuantityInStock();
        int minimum = item.getMinimumStockLevel() == null ? 0 : item.getMinimumStockLevel();
        return StockMovementResponseDto.builder()
                .id(movement.getId())
                .movementDate(movementDate(movement))
                .type(movement.getType())
                .quantity(movement.getQuantity())
                .quantityChange(signedChange(movement.getType(), quantity))
                .reference(movement.getReference())
                .notes(movement.getNotes())
                .unitCost(movement.getUnitCost())
                .totalCost(totalCost(movement.getUnitCost(), quantity))
                .inventoryItemId(item.getId())
                .itemName(item.getName())
                .itemSku(item.getSku())
                .unitOfMeasure(item.getUnitOfMeasure())
                .currentStock(stock)
                .minimumStockLevel(minimum)
                .lowStock(stock <= minimum)
                .createdBy(movement.getCreatedBy())
                .createdAt(movement.getCreatedAt())
                .build();
    }

    /** Effect of a movement on the stock: +q for IN, -q for OUT, q (signed) for ADJUSTMENT. */
    public static int signedChange(StockMovementType type, int quantity) {
        if (type == null) {
            return 0;
        }
        return switch (type) {
            case IN, ADJUSTMENT -> quantity;
            case OUT -> -quantity;
        };
    }

    private static LocalDate movementDate(StockMovement movement) {
        if (movement.getMovementDate() != null) {
            return movement.getMovementDate();
        }
        return movement.getCreatedAt() != null ? movement.getCreatedAt().toLocalDate() : null;
    }

    private static BigDecimal totalCost(BigDecimal unitCost, int quantity) {
        return unitCost == null ? null : MoneyUtil.multiply(unitCost, Math.abs((long) quantity));
    }
}
