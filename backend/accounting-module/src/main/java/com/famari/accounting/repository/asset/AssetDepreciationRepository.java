package com.famari.accounting.repository.asset;

import com.famari.accounting.entity.asset.AssetDepreciation;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssetDepreciationRepository extends JpaRepository<AssetDepreciation, Long>, JpaSpecificationExecutor<AssetDepreciation> {

    @Override
    @EntityGraph(attributePaths = {"fixedAsset", "journalEntry"})
    Page<AssetDepreciation> findAll(Specification<AssetDepreciation> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"journalEntry"})
    List<AssetDepreciation> findByFixedAssetIdOrderByDepreciationDateDesc(Long fixedAssetId);

    Optional<AssetDepreciation> findTopByFixedAssetIdOrderByDepreciationDateDesc(Long fixedAssetId);

    boolean existsByFixedAssetIdAndDepreciationDateBetween(Long fixedAssetId, LocalDate from, LocalDate to);

    long countByFixedAssetId(Long fixedAssetId);

    @Modifying(flushAutomatically = true)
    @Query("delete from AssetDepreciation d where d.fixedAsset.id = :assetId")
    int deleteByFixedAssetId(@Param("assetId") Long assetId);
}
