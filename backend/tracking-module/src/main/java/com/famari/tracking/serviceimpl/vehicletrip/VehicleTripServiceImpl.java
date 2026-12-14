package com.famari.tracking.serviceimpl.vehicletrip;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.tracking.config.TrackingProperties;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.vehicletrip.TripTotals;
import com.famari.tracking.dto.vehicletrip.VehicleTripDetailResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripFilterDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripRequestDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import com.famari.tracking.entity.gps.GpsData;
import com.famari.tracking.entity.vehicletrip.VehicleTrip;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import com.famari.tracking.mapper.gps.GpsDataMapper;
import com.famari.tracking.mapper.vehicletrip.VehicleTripMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.gps.GpsDataRepository;
import com.famari.tracking.repository.vehicletrip.VehicleTripRepository;
import com.famari.tracking.service.vehicletrip.VehicleTripService;
import com.famari.tracking.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleTripServiceImpl implements VehicleTripService {

    private static final BigDecimal MAX_EFFICIENCY = new BigDecimal(TrackingConstants.MAX_FUEL_EFFICIENCY);

    private final VehicleTripRepository tripRepository;
    private final GpsDataRepository gpsDataRepository;
    private final TrackingDeviceRepository deviceRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final VehicleTripMapper tripMapper;
    private final GpsDataMapper gpsDataMapper;
    private final TrackingProperties properties;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleTripResponseDto> search(VehicleTripFilterDto filter, Pageable pageable) {
        return tripRepository.findAll(spec(filter), pageable).map(tripMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleTripSummaryDto summary(VehicleTripFilterDto filter) {
        TripTotals totals = tripRepository.totals(spec(filter));
        return toSummary(totals);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleTripDetailResponseDto getDetail(Long id) {
        VehicleTrip trip = tripRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip", id));
        LocalDateTime start = trip.getStartTime();
        LocalDateTime end = trip.getEndTime() != null ? trip.getEndTime() : LocalDateTime.now();

        // PHP: GpsData where vehicle_id = trip vehicle and time between start_time and end_time (or now)
        long total = 0;
        List<GpsData> route = List.of();
        if (start != null && !start.isAfter(end)) {
            Long vehicleId = trip.getVehicle().getId();
            total = gpsDataRepository.countVehicleTrack(vehicleId, start, end, false);
            if (total > 0) {
                route = gpsDataRepository.findVehicleTrack(vehicleId, start, end, false, PageRequest.of(0, properties.getMaxRoutePoints()));
            }
        }
        return VehicleTripDetailResponseDto.builder()
                .trip(tripMapper.toDto(trip))
                .totalGpsPoints(total)
                .routeTruncated(total > route.size())
                .gpsStats(gpsDataMapper.toStats(GeoUtil.stats(route)))
                .route(route.stream().map(gpsDataMapper::toPoint).toList())
                .build();
    }

    @Override
    @Transactional
    public VehicleTripResponseDto create(VehicleTripRequestDto request) {
        if (request.getEndTime() != null && !request.getEndTime().isAfter(request.getStartTime())) {
            throw new BadRequestException("The end time must be a date after the start time.");
        }
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        Employee driver = null;
        if (request.getDriverId() != null) {
            driver = employeeRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new BadRequestException("The selected driver does not exist."));
        }

        VehicleTrip trip = new VehicleTrip();
        trip.setVehicle(vehicle);
        trip.setDriver(driver);
        trip.setTrackingDevice(deviceRepository.findFirstByVehicleIdOrderByIdAsc(vehicle.getId()).orElse(null));
        trip.setStartTime(request.getStartTime());
        trip.setEndTime(request.getEndTime());
        trip.setStartAddress(StringUtil.trimToNull(request.getOrigin()));
        trip.setEndAddress(StringUtil.trimToNull(request.getDestination()));
        trip.setFuelConsumed(request.getFuelConsumed());
        trip.setNotes(StringUtil.trimToNull(request.getNotes()));
        trip.setStatus(request.getStatus() != null ? request.getStatus()
                : request.getEndTime() == null ? VehicleTripStatus.ONGOING : VehicleTripStatus.COMPLETED);
        trip.setDurationMinutes(request.getEndTime() == null ? 0
                : (int) Duration.between(request.getStartTime(), request.getEndTime()).toMinutes());

        applyGpsTrack(trip, request.getDistanceKm());

        BigDecimal efficiency = VehicleTripMapper.fuelEfficiency(trip.getDistanceKm(), trip.getFuelConsumed());
        if (efficiency != null && efficiency.compareTo(MAX_EFFICIENCY) > 0) {
            throw new BadRequestException("The fuel consumed is too small for the distance travelled (over "
                    + TrackingConstants.MAX_FUEL_EFFICIENCY + " km/L).");
        }
        trip.setFuelEfficiency(efficiency);
        tripRepository.save(trip);

        auditTrail.log("vehicle_trip.created", TrackingConstants.AUDIT_VEHICLE_TRIP, trip.getId(), details(trip));
        return tripMapper.toDto(trip);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        VehicleTrip trip = tripRepository.findWithRelationsById(id).orElseThrow(() -> new ResourceNotFoundException("Trip", id));
        Map<String, Object> details = details(trip);
        tripRepository.delete(trip);
        auditTrail.log("vehicle_trip.deleted", TrackingConstants.AUDIT_VEHICLE_TRIP, id, details);
    }

    /**
     * Fills the trip's GPS figures from the vehicle's points in the trip window: start / end coordinates,
     * top and average speed, and the distance when it was not typed in.
     */
    private void applyGpsTrack(VehicleTrip trip, BigDecimal typedDistance) {
        LocalDateTime end = trip.getEndTime() != null ? trip.getEndTime() : LocalDateTime.now();
        List<GpsData> points = List.of();
        if (trip.getStartTime().isBefore(end)) {
            points = gpsDataRepository.findVehicleTrack(trip.getVehicle().getId(), trip.getStartTime(), end, true,
                    PageRequest.of(0, properties.getMaxRoutePoints()));
        }
        GeoUtil.TrackStats stats = GeoUtil.stats(points);
        if (!points.isEmpty()) {
            GpsData first = points.get(0);
            trip.setStartLatitude(first.getLatitude());
            trip.setStartLongitude(first.getLongitude());
            if (trip.getStartAddress() == null) {
                trip.setStartAddress(first.getAddress());
            }
            if (trip.getEndTime() != null) {
                GpsData last = points.get(points.size() - 1);
                trip.setEndLatitude(last.getLatitude());
                trip.setEndLongitude(last.getLongitude());
                if (trip.getEndAddress() == null) {
                    trip.setEndAddress(last.getAddress());
                }
            }
            trip.setMaxSpeed(stats.maxSpeed());
            trip.setAvgSpeed(stats.avgSpeed());
        }
        if (typedDistance != null) {
            trip.setDistanceKm(typedDistance.setScale(2, RoundingMode.HALF_UP));
        } else {
            trip.setDistanceKm(stats.distanceKm());
        }
    }

    private Specification<VehicleTrip> spec(VehicleTripFilterDto filter) {
        VehicleTripFilterDto f = filter == null ? new VehicleTripFilterDto() : filter;
        if (f.getStartDate() != null && f.getEndDate() != null && f.getStartDate().isAfter(f.getEndDate())) {
            throw new BadRequestException("The start date must be on or before the end date.");
        }
        return Specification
                .where(SpecificationUtil.<VehicleTrip>search(f.getSearch(), "startAddress", "endAddress", "vehicle.registrationNumber"))
                .and(idEquals("vehicle", f.getVehicleId()))
                .and(idEquals("driver", f.getDriverId()))
                .and(SpecificationUtil.dateTimeBetween("startTime", f.getStartDate(), f.getEndDate()))
                .and(SpecificationUtil.equal("status", f.getStatus()));
    }

    private static Specification<VehicleTrip> idEquals(String relation, Long id) {
        return (root, query, cb) -> id == null ? null : cb.equal(root.get(relation).get("id"), id);
    }

    private static VehicleTripSummaryDto toSummary(TripTotals totals) {
        BigDecimal distance = totals.distanceKm().setScale(2, RoundingMode.HALF_UP);
        BigDecimal fuel = totals.fuelConsumed().setScale(2, RoundingMode.HALF_UP);
        BigDecimal efficiency = fuel.signum() > 0
                ? distance.divide(fuel, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return VehicleTripSummaryDto.builder()
                .totalTrips(totals.count())
                .totalDistance(distance)
                .totalFuel(fuel)
                .avgEfficiency(efficiency)
                .build();
    }

    private static Map<String, Object> details(VehicleTrip trip) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("vehicle_id", trip.getVehicle() == null ? null : trip.getVehicle().getId());
        details.put("driver_id", trip.getDriver() == null ? null : trip.getDriver().getId());
        details.put("start_time", trip.getStartTime() == null ? null : trip.getStartTime().toString());
        details.put("end_time", trip.getEndTime() == null ? null : trip.getEndTime().toString());
        details.put("distance_km", trip.getDistanceKm());
        details.put("status", trip.getStatus());
        return details;
    }
}
