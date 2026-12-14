package com.famari.tracking.repository.device;

import com.famari.tracking.entity.device.TrackingDevice;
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

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingDeviceRepository extends JpaRepository<TrackingDevice, Long>, JpaSpecificationExecutor<TrackingDevice> {

    /** Paged list with the vehicle loaded in the same query. */
    @Override
    @EntityGraph(attributePaths = "vehicle")
    Page<TrackingDevice> findAll(@Nullable Specification<TrackingDevice> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "vehicle")
    List<TrackingDevice> findAll(@Nullable Specification<TrackingDevice> spec, Sort sort);

    @EntityGraph(attributePaths = "vehicle")
    Optional<TrackingDevice> findWithVehicleById(Long id);

    /** Device identification of incoming GPS messages (unique column). */
    @EntityGraph(attributePaths = "vehicle")
    Optional<TrackingDevice> findByDeviceId(String deviceId);

    boolean existsByDeviceIdIgnoreCase(String deviceId);

    boolean existsByDeviceIdIgnoreCaseAndIdNot(String deviceId, Long id);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByVehicleIdAndIdNot(Long vehicleId, Long id);

    Optional<TrackingDevice> findFirstByVehicleIdOrderByIdAsc(Long vehicleId);

    List<TrackingDevice> findByVehicleIdIn(Collection<Long> vehicleIds);

    /** Devices that communicated since the cut-off (PHP scope online()). */
    @EntityGraph(attributePaths = "vehicle")
    List<TrackingDevice> findByLastCommunicationGreaterThanEqualOrderByLastCommunicationDesc(LocalDateTime cutoff);

    long countByLastCommunicationGreaterThanEqual(LocalDateTime cutoff);

    /** Vehicles that have at least one tracking device (PHP Vehicle::whereHas('trackingDevice')). */
    @Query("select count(distinct d.vehicle.id) from TrackingDevice d where d.vehicle is not null")
    long countTrackedVehicles();

    /** Keeps the is_online column in line with the 10-minute rule for devices that went silent. */
    @Modifying
    @Query("""
            update TrackingDevice d set d.isOnline = false
            where d.isOnline = true and (d.lastCommunication is null or d.lastCommunication < :cutoff)
            """)
    int markOfflineBefore(@Param("cutoff") LocalDateTime cutoff);
}
