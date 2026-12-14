package com.famari.accounting.repository.asset;

import com.famari.accounting.entity.asset.FixedAsset;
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
public interface FixedAssetRepository extends JpaRepository<FixedAsset, Long>, JpaSpecificationExecutor<FixedAsset> {

    @Override
    @EntityGraph(attributePaths = {"supplier", "chartOfAccount", "depreciationAccount", "expenseAccount"})
    Page<FixedAsset> findAll(Specification<FixedAsset> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"supplier", "chartOfAccount", "depreciationAccount", "expenseAccount"})
    @Query("select a from FixedAsset a where a.id = :id")
    Optional<FixedAsset> findDetailedById(@Param("id") Long id);

    /** Locks the asset while depreciation is recorded (no double depreciation). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from FixedAsset a where a.id = :id")
    Optional<FixedAsset> findByIdForUpdate(@Param("id") Long id);

    boolean existsByAssetCodeIgnoreCase(String assetCode);

    boolean existsByAssetCodeIgnoreCaseAndIdNot(String assetCode, Long id);

    @Query("select coalesce(sum(a.purchaseCost), 0) as totalCost, coalesce(sum(a.accumulatedDepreciation), 0) as totalDepreciation, "
            + "coalesce(sum(a.currentValue), 0) as totalCurrentValue, count(a) as totalAssets from FixedAsset a")
    FixedAssetTotalsView totals();

    @Query("select coalesce(sum(a.currentValue), 0) from FixedAsset a")
    BigDecimal sumCurrentValue();

    @Query("select distinct a.category from FixedAsset a order by a.category")
    List<String> findCategories();
}
