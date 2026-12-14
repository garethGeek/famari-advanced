package com.famari.inventory.service.movement;

import com.famari.inventory.dto.movement.StockMovementRequestDto;
import com.famari.inventory.dto.movement.StockMovementResponseDto;
import com.famari.inventory.enums.movement.StockMovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/**
 * Stock movements (PHP InventoryController movements/createMovement/storeMovement).
 * Movements are a ledger: they are recorded, never edited or deleted (correct with an ADJUSTMENT).
 */
public interface StockMovementService {

    Page<StockMovementResponseDto> search(String search, Long inventoryItemId, StockMovementType type,
                                          LocalDate dateFrom, LocalDate dateTo, Pageable pageable);

    StockMovementResponseDto getById(Long id);

    /**
     * Records the movement and updates the item's stock in one transaction (item row locked).
     * OUT and negative ADJUSTMENT are refused (422, INSUFFICIENT_STOCK) when the stock would go below zero.
     */
    StockMovementResponseDto create(StockMovementRequestDto request);
}
