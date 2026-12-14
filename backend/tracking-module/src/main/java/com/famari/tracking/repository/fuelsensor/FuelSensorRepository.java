package com.famari.tracking.repository.fuelsensor;

import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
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
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface FuelSensorRepository extends JpaRepository<FuelSensor, Long>, JpaSpecificationExecutor<FuelSensor> {

    @Override
    @EntityGraph(attributePaths = {"vehicle", "trackingDevice"})
    Page<FuelSensor> findAll(@Nullable Specification<FuelSensor> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"vehicle", "trackingDevice"})
    List<FuelSensor> findAll(@Nullable Specification<FuelSensor> spec, Sort sort);

    @EntityGraph(attributePaths = {"vehicle", "trackingDevice"})
    Optional<FuelSensor> findWithRelationsById(Long id);

    boolean existsBySensorIdIgnoreCase(String sensorId);

    boolean existsBySensorIdIgnoreCaseAndIdNot(String sensorId, Long id);

    /** Sensors of several vehicles, oldest first (PHP $vehicle->fuelSensors->first()). */
    List<FuelSensor> findByVehicleIdInOrderByIdAsc(Collection<Long> vehicleIds);

    /** Sensors wired to a device, updated from its GPS messages. */
    List<FuelSensor> findByTrackingDeviceIdAndStatus(Long trackingDeviceId, FuelSensorStatus status);

    /** Sensors go with their device (PHP foreign key ON DELETE CASCADE). */
    @Modifying
    @Query("delete from FuelSensor s where s.trackingDevice.id = :deviceId")
    int deleteByTrackingDeviceId(@Param("deviceId") Long deviceId);
}
