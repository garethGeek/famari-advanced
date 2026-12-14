package com.famari.fleet.repository.vehicle;

import com.famari.fleet.entity.vehicle.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);

    boolean existsByChassisNumberIgnoreCase(String chassisNumber);

    boolean existsByChassisNumberIgnoreCaseAndIdNot(String chassisNumber, Long id);

    /*
     * Activity counters for the vehicle detail page and the delete guard. The trips, fuel_records
     * and maintenance_records tables belong to modules that depend on this one (trip, fuel, workshop),
     * so they are read with native SQL instead of their entities.
     */

    @Query(value = "select count(*) from trips where vehicle_id = :vehicleId", nativeQuery = true)
    long countTrips(@Param("vehicleId") Long vehicleId);

    @Query(value = "select count(*) from fuel_records where vehicle_id = :vehicleId", nativeQuery = true)
    long countFuelRecords(@Param("vehicleId") Long vehicleId);

    @Query(value = "select coalesce(sum(liters), 0) from fuel_records where vehicle_id = :vehicleId", nativeQuery = true)
    long sumFuelLiters(@Param("vehicleId") Long vehicleId);

    @Query(value = "select count(*) from maintenance_records where vehicle_id = :vehicleId", nativeQuery = true)
    long countMaintenanceRecords(@Param("vehicleId") Long vehicleId);
}
