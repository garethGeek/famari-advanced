package com.famari.workshop.serviceimpl.requisition;

import com.famari.common.exception.BadRequestException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.repository.item.InventoryItemRepository;
import com.famari.workshop.dto.requisition.RequisitionItemRequestDto;
import com.famari.workshop.entity.requisition.RequisitionListItem;
import com.famari.workshop.enums.requisition.RequisitionListItemStatus;
import com.famari.workshop.util.requisition.RequisitionWorkflow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Turns requisition request lines into item entities (PHP RequisitionListController@store/@update loop):
 * resolves the inventory item (or creates it from newInventoryName, PHP firstOrCreate by name),
 * takes the unit price from inventory and computes the line total. Runs inside the caller's transaction.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class RequisitionItemBuilder {

    private static final String AUTO_SKU_PREFIX = "AUTO-";
    private static final int SKU_ATTEMPTS = 10;

    private final InventoryItemRepository inventoryItemRepository;

    /** New, unsaved item entities in request order (status PENDING). */
    List<RequisitionListItem> build(List<RequisitionItemRequestDto> lines) {
        Map<Long, InventoryItem> selected = loadSelected(lines);
        Map<String, InventoryItem> createdByName = new HashMap<>();
        List<RequisitionListItem> items = new ArrayList<>(lines.size());
        for (RequisitionItemRequestDto line : lines) {
            InventoryItem inventory = line.getInventoryItemId() != null
                    ? selected.get(line.getInventoryItemId())
                    : findOrCreate(line.getNewInventoryName().trim(), line.getItemType(), createdByName);
            items.add(toItem(line, inventory));
        }
        return items;
    }

    BigDecimal total(List<RequisitionListItem> items) {
        BigDecimal total = MoneyUtil.round(BigDecimal.ZERO);
        for (RequisitionListItem item : items) {
            total = MoneyUtil.add(total, item.getTotalPrice());
        }
        return total;
    }

    private RequisitionListItem toItem(RequisitionItemRequestDto line, InventoryItem inventory) {
        BigDecimal unitPrice = MoneyUtil.round(inventory.getUnitPrice());
        String unit = Objects.requireNonNullElse(
                StringUtil.trimToNull(line.getUnit()),
                Objects.requireNonNullElse(StringUtil.trimToNull(inventory.getUnitOfMeasure()), RequisitionWorkflow.DEFAULT_UNIT));

        RequisitionListItem item = new RequisitionListItem();
        item.setItemName(inventory.getName());
        item.setDescription(StringUtil.trimToNull(line.getDescription()));
        item.setItemType(line.getItemType());
        item.setInventoryItem(inventory);
        item.setQuantity(line.getQuantity());
        item.setUnit(unit);
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(MoneyUtil.multiply(unitPrice, line.getQuantity()));
        item.setRemarks(StringUtil.trimToNull(line.getRemarks()));
        item.setStatus(RequisitionListItemStatus.PENDING);
        return item;
    }

    /** All picked inventory items in one query; an unknown id is a 400 (PHP exists:inventory_items,id). */
    private Map<Long, InventoryItem> loadSelected(List<RequisitionItemRequestDto> lines) {
        Set<Long> ids = lines.stream()
                .map(RequisitionItemRequestDto::getInventoryItemId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, InventoryItem> found = inventoryItemRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(InventoryItem::getId, Function.identity()));
        for (Long id : ids) {
            if (!found.containsKey(id)) {
                throw new BadRequestException("The selected inventory item (id " + id + ") does not exist");
            }
        }
        return found;
    }

    /**
     * PHP InventoryItem::firstOrCreate(['name' => ...]): reuse an item with the same name
     * (case-insensitive, as MySQL compared it), else create one with zero price and stock.
     */
    private InventoryItem findOrCreate(String name, String itemType, Map<String, InventoryItem> createdByName) {
        String key = name.toLowerCase(Locale.ROOT);
        InventoryItem cached = createdByName.get(key);
        if (cached != null) {
            return cached;
        }
        Specification<InventoryItem> sameName = (root, query, cb) -> cb.equal(cb.lower(root.get("name")), key);
        InventoryItem item = inventoryItemRepository.findAll(sameName).stream().findFirst().orElseGet(() -> {
            InventoryItem created = new InventoryItem();
            created.setName(name);
            created.setSku(uniqueSku());
            created.setDescription("Created from requisition");
            created.setCategory(itemType);
            created.setUnitPrice(MoneyUtil.round(BigDecimal.ZERO));
            created.setQuantityInStock(0);
            created.setMinimumStockLevel(0);
            created.setStatus("active");
            InventoryItem saved = inventoryItemRepository.save(created);
            log.info("Inventory item '{}' ({}) created from a requisition", saved.getName(), saved.getSku());
            return saved;
        });
        createdByName.put(key, item);
        return item;
    }

    /** inventory_items.sku is NOT NULL and unique; PHP did not set it (insert failed in strict MySQL). */
    private String uniqueSku() {
        for (int i = 0; i < SKU_ATTEMPTS; i++) {
            String sku = AUTO_SKU_PREFIX + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
            Specification<InventoryItem> sameSku = (root, query, cb) -> cb.equal(root.get("sku"), sku);
            if (!inventoryItemRepository.exists(sameSku)) {
                return sku;
            }
        }
        throw new IllegalStateException("Could not generate a unique SKU for a new inventory item");
    }
}
