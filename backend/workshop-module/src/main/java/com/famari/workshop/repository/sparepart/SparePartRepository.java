package com.famari.workshop.repository.sparepart;

import com.famari.workshop.entity.sparepart.SparePart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SparePartRepository extends JpaRepository<SparePart, Long>, JpaSpecificationExecutor<SparePart> {

    boolean existsByPartNumberIgnoreCase(String partNumber);

    boolean existsByPartNumberIgnoreCaseAndIdNot(String partNumber, Long id);

    /** Row-locked read before a stock change, so two approvals cannot both use the same units. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SparePart s where s.id = :id")
    Optional<SparePart> findByIdForUpdate(@Param("id") Long id);

    /** Out of stock: nothing left. */
    long countByStockQuantityLessThanEqual(Integer quantity);

    /** Low stock: some left but at or below the minimum (PHP SparePart::stock_status). */
    @Query("select count(s) from SparePart s where s.stockQuantity > 0 and s.stockQuantity <= s.minimumStock")
    long countLowStock();

    /** In stock: above the minimum. */
    @Query("select count(s) from SparePart s where s.stockQuantity > 0 and s.stockQuantity > s.minimumStock")
    long countInStock();
}
