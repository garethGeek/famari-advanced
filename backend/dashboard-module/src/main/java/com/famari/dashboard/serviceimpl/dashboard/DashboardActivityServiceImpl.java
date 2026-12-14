package com.famari.dashboard.serviceimpl.dashboard;

import com.famari.common.util.DateUtil;
import com.famari.dashboard.constants.DashboardConstants;
import com.famari.dashboard.dto.dashboard.RecentActivityResponseDto;
import com.famari.dashboard.dto.dashboard.UpcomingMaintenanceResponseDto;
import com.famari.dashboard.dto.dashboard.VehicleActivityResponseDto;
import com.famari.dashboard.enums.dashboard.VehicleActivityStatus;
import com.famari.dashboard.mapper.dashboard.DashboardActivityMapper;
import com.famari.dashboard.repository.dashboard.DashboardActivityRepository;
import com.famari.dashboard.service.dashboard.DashboardActivityService;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.trip.entity.trip.Trip;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Ports the three lists of PHP DashboardController@index: fleet activity, recent activities and upcoming maintenance.
 * Each list is built from a few short queries (no per-row queries).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardActivityServiceImpl implements DashboardActivityService {

    private final DashboardActivityRepository activityRepository;
    private final DashboardActivityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<VehicleActivityResponseDto> getVehicleActivities() {
        List<Vehicle> vehicles = activityRepository.findFirstVehicles(DashboardConstants.VEHICLE_ACTIVITY_LIMIT);
        List<Long> ids = vehicles.stream().map(Vehicle::getId).toList();
        Map<Long, Long> activeTrips = activityRepository.countTripsByVehicle(ids, DashboardConstants.ACTIVE_TRIP_STATUSES);
        Map<Long, Trip> lastTrips = activityRepository.findLatestTripByVehicle(ids);
        LocalDate expiryLimit = DateUtil.today().plusDays(DashboardConstants.EXPIRY_ALERT_DAYS);

        List<VehicleActivityResponseDto> rows = new ArrayList<>(vehicles.size());
        for (Vehicle vehicle : vehicles) {
            long active = activeTrips.getOrDefault(vehicle.getId(), 0L);
            boolean maintenanceDue = isMaintenanceDue(vehicle, expiryLimit);
            rows.add(mapper.toVehicleActivity(vehicle, lastTrips.get(vehicle.getId()), active,
                    activityStatus(vehicle.getStatus(), active, maintenanceDue), maintenanceDue));
        }
        // Stable sort: same priority keeps the vehicle order.
        rows.sort(Comparator.comparingInt((VehicleActivityResponseDto r) -> r.getStatus().getPriority()).reversed());
        return rows;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecentActivityResponseDto> getRecentActivities() {
        LocalDateTime since = DateUtil.startOfDay(DateUtil.today().minusDays(DashboardConstants.RECENT_ACTIVITY_DAYS));
        return Stream.of(
                        activityRepository.findTripsCreatedSince(since, DashboardConstants.RECENT_TRIPS).stream()
                                .map(mapper::fromTrip),
                        activityRepository.findEmployeesCreatedSince(since, DashboardConstants.RECENT_EMPLOYEES).stream()
                                .map(mapper::fromEmployee),
                        activityRepository.findVehiclesCreatedSince(since, DashboardConstants.RECENT_VEHICLES).stream()
                                .map(mapper::fromVehicle),
                        activityRepository.findCustomersCreatedSince(since, DashboardConstants.RECENT_CUSTOMERS).stream()
                                .map(mapper::fromCustomer),
                        activityRepository.findMaintenanceRequestsCreatedSince(since, DashboardConstants.RECENT_MAINTENANCE_REQUESTS).stream()
                                .map(mapper::fromMaintenanceRequest))
                .flatMap(s -> s)
                .sorted(Comparator.comparing(RecentActivityResponseDto::getOccurredAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(DashboardConstants.RECENT_ACTIVITY_LIMIT)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UpcomingMaintenanceResponseDto> getUpcomingMaintenance() {
        LocalDate today = DateUtil.today();
        LocalDate until = today.plusDays(DashboardConstants.UPCOMING_MAINTENANCE_DAYS);
        int limit = DashboardConstants.UPCOMING_MAINTENANCE_LIMIT;

        Stream<UpcomingMaintenanceResponseDto> scheduled = activityRepository
                .findSchedulesDueBetween(DateUtil.startOfDay(today), DateUtil.endOfDay(until),
                        MaintenanceScheduleStatus.CANCELLED, limit)
                .stream()
                .map(s -> mapper.fromSchedule(s, today));
        Stream<UpcomingMaintenanceResponseDto> records = activityRepository
                .findRecordsWithNextServiceBetween(today, until, limit)
                .stream()
                .map(r -> mapper.fromRecord(r, today));

        return Stream.concat(scheduled, records)
                .sorted(Comparator.comparingLong(UpcomingMaintenanceResponseDto::getDaysUntil))
                .limit(limit)
                .toList();
    }

    /** Insurance, fitness or registration expiring on or before the limit (already expired included). */
    private static boolean isMaintenanceDue(Vehicle vehicle, LocalDate limit) {
        return Stream.of(vehicle.getInsuranceExpiry(), vehicle.getFitnessExpiry(), vehicle.getRegistrationExpiry())
                .anyMatch(date -> date != null && !date.isAfter(limit));
    }

    /** PHP rules: on a trip wins; then the vehicle's own status; "available" with expiring papers is "maintenance due". */
    private static VehicleActivityStatus activityStatus(VehicleStatus status, long activeTrips, boolean maintenanceDue) {
        if (activeTrips > 0) {
            return VehicleActivityStatus.ON_TRIP;
        }
        VehicleActivityStatus result = switch (status == null ? VehicleStatus.AVAILABLE : status) {
            case MAINTENANCE -> VehicleActivityStatus.MAINTENANCE;
            case OUT_OF_SERVICE -> VehicleActivityStatus.OUT_OF_SERVICE;
            case IN_USE -> VehicleActivityStatus.IN_USE;
            case AVAILABLE -> VehicleActivityStatus.AVAILABLE;
        };
        return maintenanceDue && result == VehicleActivityStatus.AVAILABLE ? VehicleActivityStatus.MAINTENANCE_DUE : result;
    }
}
