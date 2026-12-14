package com.famari.fuel.repository.station;

import com.famari.fuel.entity.station.FuelStation;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuelStationRepository extends JpaRepository<FuelStation, Long>, JpaSpecificationExecutor<FuelStation> {

    long countByIsActiveTrue();

    List<FuelStation> findByIsActiveTrue(Sort sort);

    @Query("select avg(s.currentDieselPrice) from FuelStation s where s.isActive = true and s.currentDieselPrice > 0")
    Double averageDieselPrice();

    @Query("select avg(s.currentPetrolPrice) from FuelStation s where s.isActive = true and s.currentPetrolPrice > 0")
    Double averagePetrolPrice();

    @Query("""
            select count(distinct lower(trim(s.brand))) from FuelStation s
            where s.isActive = true and s.brand is not null and trim(s.brand) <> ''
            """)
    long countDistinctActiveBrands();
}
