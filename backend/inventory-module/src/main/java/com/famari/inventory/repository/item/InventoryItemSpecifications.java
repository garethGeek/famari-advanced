package com.famari.inventory.repository.item;

import com.famari.common.util.StringUtil;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Item filters that SpecificationUtil does not cover. Each returns null (no filter) for a null value.
 */
public final class InventoryItemSpecifications {

    private InventoryItemSpecifications() {
    }

    /** Case-insensitive match on the stored lower-case status. */
    public static Specification<InventoryItem> status(InventoryItemStatus status) {
        return (root, query, cb) -> status == null ? null
                : cb.equal(cb.lower(root.get("status")), status.value());
    }

    public static Specification<InventoryItem> category(String category) {
        return (root, query, cb) -> StringUtil.isBlank(category) ? null
                : cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase(Locale.ROOT));
    }

    /** Uses the supplier_id column directly (no join). */
    public static Specification<InventoryItem> supplierId(Long supplierId) {
        return (root, query, cb) -> supplierId == null ? null
                : cb.equal(root.get("supplier").get("id"), supplierId);
    }

    /** Same rules, in the same order, as StockLevel.of(...). */
    public static Specification<InventoryItem> stockLevel(StockLevel level) {
        return (root, query, cb) -> {
            if (level == null) {
                return null;
            }
            Path<Integer> qty = root.get("quantityInStock");
            Path<Integer> min = root.get("minimumStockLevel");
            Path<Integer> max = root.get("maximumStockLevel");
            return switch (level) {
                case OUT_OF_STOCK -> cb.le(qty, 0);
                case LOW_STOCK -> cb.and(cb.gt(qty, 0), cb.le(qty, min));
                case OVERSTOCK -> cb.and(cb.gt(qty, 0), cb.gt(qty, min), cb.isNotNull(max), cb.ge(qty, max));
                case IN_STOCK -> cb.and(cb.gt(qty, 0), cb.gt(qty, min), cb.or(cb.isNull(max), cb.lt(qty, max)));
            };
        };
    }
}
