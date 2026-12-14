package com.famari.inventory.repository.movement;

import com.famari.inventory.entity.movement.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long>, JpaSpecificationExecutor<StockMovement> {

    /** Paged search with the item fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "inventoryItem")
    Page<StockMovement> findAll(Specification<StockMovement> spec, Pageable pageable);

    @EntityGraph(attributePaths = "inventoryItem")
    Optional<StockMovement> findWithItemById(Long id);

    long countByInventoryItemId(Long inventoryItemId);

    /** The PHP schema deletes an item's movements with the item (ON DELETE CASCADE). */
    @Modifying(flushAutomatically = true)
    @Query("delete from StockMovement m where m.inventoryItem.id = :itemId")
    int deleteByInventoryItemId(@Param("itemId") Long itemId);
}
