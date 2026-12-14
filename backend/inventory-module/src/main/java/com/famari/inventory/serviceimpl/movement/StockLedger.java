package com.famari.inventory.serviceimpl.movement;

import com.famari.common.audit.AuditTrail;
import com.famari.common.constants.ResponseCode;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.constants.InventoryConstants;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.entity.movement.StockMovement;
import com.famari.inventory.enums.movement.StockMovementType;
import com.famari.inventory.mapper.movement.StockMovementMapper;
import com.famari.inventory.repository.movement.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The only place where an item's stock changes: applies a movement to the item and stores it.
 * The caller must pass an item loaded with a row lock (InventoryItemRepository.findByIdForUpdate)
 * or a new item, inside its own transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockLedger {

    private final StockMovementRepository movementRepository;
    private final AuditTrail auditTrail;

    /**
     * @param quantity IN/OUT: at least 1; ADJUSTMENT: the signed change, not zero
     * @throws BadRequestException   for a quantity that does not fit the type
     * @throws InvalidStateException (INSUFFICIENT_STOCK) when the stock would go below zero
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public StockMovement record(InventoryItem item, StockMovementType type, int quantity, LocalDate date,
                                String reference, String notes, BigDecimal unitCost) {
        validateQuantity(type, quantity);
        int before = item.getQuantityInStock() == null ? 0 : item.getQuantityInStock();
        long after = (long) before + StockMovementMapper.signedChange(type, quantity);
        if (after < 0) {
            throw new InvalidStateException(insufficientMessage(item, type, quantity, before), ResponseCode.INSUFFICIENT_STOCK);
        }
        if (after > InventoryConstants.MAX_QUANTITY) {
            throw new BadRequestException("The stock of " + item.getName() + " would exceed " + InventoryConstants.MAX_QUANTITY);
        }
        item.setQuantityInStock((int) after);

        StockMovement movement = new StockMovement();
        movement.setInventoryItem(item);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setMovementDate(date);
        movement.setReference(StringUtil.trimToNull(reference));
        movement.setNotes(StringUtil.trimToNull(notes));
        movement.setUnitCost(unitCost == null ? null : MoneyUtil.round(unitCost));
        movementRepository.save(movement);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("movement_id", movement.getId());
        details.put("inventory_item_id", item.getId());
        details.put("sku", item.getSku());
        details.put("type", type.name());
        details.put("quantity", quantity);
        details.put("stock_before", before);
        details.put("stock_after", (int) after);
        details.put("reference", movement.getReference());
        auditTrail.log(InventoryConstants.AUDIT_STOCK_PREFIX + type.name().toLowerCase(Locale.ROOT),
                "InventoryItem", item.getId(), details);
        log.info("Stock {} of {} for item {} ({}): {} -> {}", type, quantity, item.getId(), item.getSku(), before, after);
        return movement;
    }

    private static void validateQuantity(StockMovementType type, int quantity) {
        if (type == null) {
            throw new BadRequestException("Movement type is required");
        }
        if (Math.abs((long) quantity) > InventoryConstants.MAX_QUANTITY) {
            throw new BadRequestException("Quantity is too large");
        }
        if (type == StockMovementType.ADJUSTMENT) {
            if (quantity == 0) {
                throw new BadRequestException("An adjustment quantity cannot be zero");
            }
        } else if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }
    }

    private static String insufficientMessage(InventoryItem item, StockMovementType type, int quantity, int before) {
        String unit = StringUtil.hasText(item.getUnitOfMeasure()) ? " " + item.getUnitOfMeasure() : "";
        if (type == StockMovementType.OUT) {
            return "Insufficient stock for " + item.getName() + ": " + before + unit + " available, "
                    + quantity + unit + " requested";
        }
        return "This adjustment would make the stock of " + item.getName() + " negative (" + before + unit + " available)";
    }
}
