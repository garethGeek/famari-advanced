package com.famari.inventory.service.item;

import com.famari.common.dto.LookupDto;
import com.famari.inventory.dto.item.InventoryItemRequestDto;
import com.famari.inventory.dto.item.InventoryItemResponseDto;
import com.famari.inventory.dto.item.InventoryStatsResponseDto;
import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Inventory items (PHP InventoryController items*, InventoryItem model).
 */
public interface InventoryItemService {

    Page<InventoryItemResponseDto> search(String search, String category, InventoryItemStatus status,
                                          StockLevel stockLevel, Long supplierId, Pageable pageable);

    /** Active items for dropdowns (code = item code), optionally filtered by name/code. */
    List<LookupDto> lookup(String search);

    /** Distinct categories already used, for filters and the form's suggestions. */
    List<String> categories();

    InventoryStatsResponseDto stats();

    InventoryItemResponseDto getById(Long id);

    /** A quantity above zero is recorded as an opening-stock IN movement. */
    InventoryItemResponseDto create(InventoryItemRequestDto request);

    /** A changed quantity is recorded as an ADJUSTMENT movement (the stock change is atomic with the update). */
    InventoryItemResponseDto update(Long id, InventoryItemRequestDto request);

    /** Deletes the item and its stock movements (PHP schema: ON DELETE CASCADE). */
    void delete(Long id);
}
