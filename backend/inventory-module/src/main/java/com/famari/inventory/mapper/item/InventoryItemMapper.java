package com.famari.inventory.mapper.item;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.MoneyUtil;
import com.famari.inventory.dto.item.InventoryItemResponseDto;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.entity.supplier.Supplier;
import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * InventoryItem entity -> DTOs. Call inside a transaction (supplier is lazy).
 */
@Component
public class InventoryItemMapper {

    public InventoryItemResponseDto toDto(InventoryItem item) {
        Supplier supplier = item.getSupplier();
        return InventoryItemResponseDto.builder()
                .id(item.getId())
                .sku(item.getSku())
                .name(item.getName())
                .description(item.getDescription())
                .category(item.getCategory())
                .quantityInStock(item.getQuantityInStock())
                .minimumStockLevel(item.getMinimumStockLevel())
                .maximumStockLevel(item.getMaximumStockLevel())
                .unitPrice(item.getUnitPrice())
                .unitOfMeasure(item.getUnitOfMeasure())
                .location(item.getLocation())
                .status(InventoryItemStatus.fromValue(item.getStatus()))
                .stockLevel(StockLevel.of(item.getQuantityInStock(), item.getMinimumStockLevel(), item.getMaximumStockLevel()))
                .stockValue(stockValue(item))
                .supplierId(supplier != null ? supplier.getId() : null)
                .supplierName(supplier != null ? supplier.getName() : null)
                .createdAt(item.getCreatedAt())
                .createdBy(item.getCreatedBy())
                .updatedAt(item.getUpdatedAt())
                .updatedBy(item.getUpdatedBy())
                .build();
    }

    /** {id, name, code = item code (SKU)} for dropdowns. */
    public LookupDto toLookup(InventoryItem item) {
        return new LookupDto(item.getId(), item.getName(), item.getSku());
    }

    /** Values written to the audit log. */
    public Map<String, Object> snapshot(InventoryItem item) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sku", item.getSku());
        m.put("name", item.getName());
        m.put("category", item.getCategory());
        m.put("quantity_in_stock", item.getQuantityInStock());
        m.put("minimum_stock_level", item.getMinimumStockLevel());
        m.put("maximum_stock_level", item.getMaximumStockLevel());
        m.put("unit_price", item.getUnitPrice());
        m.put("unit_of_measure", item.getUnitOfMeasure());
        m.put("location", item.getLocation());
        m.put("status", item.getStatus());
        m.put("supplier_id", item.getSupplier() != null ? item.getSupplier().getId() : null);
        return m;
    }

    private static BigDecimal stockValue(InventoryItem item) {
        int qty = item.getQuantityInStock() == null ? 0 : item.getQuantityInStock();
        return MoneyUtil.multiply(item.getUnitPrice(), qty);
    }
}
