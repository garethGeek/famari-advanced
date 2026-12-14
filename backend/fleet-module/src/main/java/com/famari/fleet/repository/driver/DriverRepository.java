package com.famari.fleet.repository.driver;

import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.enums.driver.DriverStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    /** List page: the employee is fetched in the same query (no N+1). */
    @Override
    @EntityGraph(attributePaths = "employee")
    @NonNull
    Page<Driver> findAll(@Nullable Specification<Driver> spec, @NonNull Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "employee")
    @NonNull
    List<Driver> findAll(@Nullable Specification<Driver> spec, @NonNull Sort sort);

    @EntityGraph(attributePaths = "employee")
    Optional<Driver> findWithEmployeeById(Long id);

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);

    boolean existsByLicenseNumberIgnoreCaseAndIdNot(String licenseNumber, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByEmployeeId(Long employeeId);

    long countByStatus(DriverStatus status);

    long countByEmployeeIsNotNull();

    long countByEmployeeIsNull();

    long countByLicenseExpiryLessThanEqual(LocalDate date);

    @EntityGraph(attributePaths = "employee")
    List<Driver> findByLicenseExpiryLessThanEqualOrderByLicenseExpiryAsc(LocalDate date);

    /* trips and fuel_records belong to modules that depend on this one: native SQL. */

    @Query(value = "select count(*) from trips where driver_id = :driverId", nativeQuery = true)
    long countTrips(@Param("driverId") Long driverId);

    @Query(value = """
            select t.id as id, t.origin as origin, t.destination as destination, t.status as status,
                   t.departure_time as "departureTime", t.created_at as "createdAt"
            from trips t
            where t.driver_id = :driverId
            order by t.created_at desc, t.id desc
            limit :limit
            """, nativeQuery = true)
    List<DriverTripView> findRecentTrips(@Param("driverId") Long driverId, @Param("limit") int limit);

    /** PHP schema: fuel_records.driver_id ON DELETE SET NULL. */
    @Modifying
    @Query(value = "update fuel_records set driver_id = null where driver_id = :driverId", nativeQuery = true)
    int detachFuelRecords(@Param("driverId") Long driverId);
}
