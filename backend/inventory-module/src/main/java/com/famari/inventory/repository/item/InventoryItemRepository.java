package com.famari.inventory.repository.item;

import com.famari.inventory.entity.item.InventoryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long>, JpaSpecificationExecutor<InventoryItem> {

    /** Paged search with the supplier fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "supplier")
    Page<InventoryItem> findAll(Specification<InventoryItem> spec, Pageable pageable);

    @EntityGraph(attributePaths = "supplier")
    Optional<InventoryItem> findWithSupplierById(Long id);

    /** Row lock for stock changes, so two movements on the same item cannot interleave. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItem i where i.id = :id")
    Optional<InventoryItem> findByIdForUpdate(@Param("id") Long id);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    long countBySupplierId(Long supplierId);

    @Query("select count(i) from InventoryItem i where lower(i.status) = lower(:status)")
    long countByStatus(@Param("status") String status);

    /** PHP InventoryItem::scopeLowStock: quantity_in_stock <= minimum_stock_level. */
    @Query("select count(i) from InventoryItem i where i.quantityInStock <= i.minimumStockLevel")
    long countLowStock();

    @Query("select count(i) from InventoryItem i where i.quantityInStock <= 0")
    long countOutOfStock();

    /** Sum of quantity x unit price (items without a price count as zero). Null when there are no priced items. */
    @Query("select sum(i.quantityInStock * i.unitPrice) from InventoryItem i where i.unitPrice is not null")
    BigDecimal sumStockValue();

    @Query("select distinct i.category from InventoryItem i where i.category is not null and i.category <> '' order by i.category")
    List<String> findDistinctCategories();
}
