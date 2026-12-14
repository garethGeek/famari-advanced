package com.famari.trip.serviceimpl.trip;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.repository.customer.CustomerRepository;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.driver.DriverRepository;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.trip.dto.trip.TripCreateRequestDto;
import com.famari.trip.dto.trip.TripResponseDto;
import com.famari.trip.dto.trip.TripSaveResultDto;
import com.famari.trip.dto.trip.TripStatsResponseDto;
import com.famari.trip.dto.trip.TripUpdateRequestDto;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import com.famari.trip.mapper.trip.TripMapper;
import com.famari.trip.repository.trip.TripRepository;
import com.famari.trip.repository.trip.TripStatusTotals;
import com.famari.trip.service.trip.TripNotificationService;
import com.famari.trip.service.trip.TripService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    /** PHP: arrival = end_date + (end_time ?? '23:59:59'). */
    private static final LocalTime DEFAULT_END_TIME = LocalTime.of(23, 59, 59);

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final CustomerRepository customerRepository;
    private final TripMapper tripMapper;
    private final TripNotificationService tripNotificationService;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<TripResponseDto> search(String search, TripStatus status, Long vehicleId, Long driverId, Long customerId,
                                        LocalDate from, LocalDate to, Pageable pageable) {
        Specification<Trip> spec = Specification
                .where(SpecificationUtil.<Trip>search(search, "origin", "destination", "notes",
                        "vehicle.registrationNumber", "driver.firstName", "driver.lastName", "customer.name"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("driver.id", driverId))
                .and(SpecificationUtil.equal("customer.id", customerId))
                .and(SpecificationUtil.dateTimeBetween("departureTime", from, to));
        return tripRepository.findAll(spec, pageable).map(tripMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponseDto getById(Long id) {
        return tripMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public TripSaveResultDto create(TripCreateRequestDto request) {
        LocalDateTime departure = LocalDateTime.of(request.getStartDate(), request.getStartTime());
        LocalDateTime arrival = null;
        if (request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                throw new BadRequestException("The end date must be a date after or equal to the start date.");
            }
            arrival = LocalDateTime.of(request.getEndDate(),
                    request.getEndTime() == null ? DEFAULT_END_TIME : request.getEndTime());
            if (arrival.isBefore(departure)) {
                throw new BadRequestException("The end time must be after the start time.");
            }
        }

        Trip trip = new Trip();
        trip.setVehicle(vehicle(request.getVehicleId()));
        trip.setDriver(driver(request.getDriverId()));
        trip.setCustomer(customer(request.getCustomerId()));
        trip.setOrigin(request.getOrigin().trim());
        trip.setDestination(request.getDestination().trim());
        trip.setDepartureTime(departure);
        trip.setArrivalTime(arrival);
        trip.setDistance(request.getDistance());
        trip.setTotalCost(request.getTotalCost() == null ? null : MoneyUtil.round(request.getTotalCost()));
        trip.setNotes(StringUtil.trimToNull(request.getPurpose()));
        trip.setStatus(TripStatus.SCHEDULED);
        tripRepository.saveAndFlush(trip); // fail on database rules before any SMS goes out

        auditTrail.log("trip.created", "Trip", trip.getId(), summary(trip));
        String smsOutcome = tripNotificationService.notifyAssignment(trip);
        return new TripSaveResultDto(tripMapper.toDto(trip), "Trip created successfully." + smsOutcome);
    }

    @Override
    @Transactional
    public TripSaveResultDto update(Long id, TripUpdateRequestDto request) {
        if (!request.getArrivalTime().isAfter(request.getDepartureTime())) {
            throw new BadRequestException("The expected delivery date must be after the pickup date.");
        }
        Trip trip = find(id);
        TripStatus oldStatus = trip.getStatus();
        Map<String, Object> before = summary(trip);

        trip.setVehicle(vehicle(request.getVehicleId()));
        trip.setDriver(driver(request.getDriverId()));
        trip.setCustomer(customer(request.getCustomerId()));
        trip.setOrigin(request.getOrigin().trim());
        trip.setDestination(request.getDestination().trim());
        trip.setDepartureTime(request.getDepartureTime());
        trip.setArrivalTime(request.getArrivalTime());
        trip.setTotalCost(MoneyUtil.round(request.getTotalCost()));
        trip.setNotes(request.getCargoDescription().trim());
        trip.setCargoWeight(request.getCargoWeight());
        trip.setStatus(request.getStatus());
        trip.setDistance(request.getDistance());
        trip.setFuelCost(request.getFuelCost() == null ? null : MoneyUtil.round(request.getFuelCost()));
        tripRepository.saveAndFlush(trip);

        auditTrail.logChange("trip.updated", "Trip", trip.getId(), before, summary(trip));
        if (oldStatus != trip.getStatus()) {
            tripNotificationService.notifyStatusChange(trip, oldStatus);
        }
        return new TripSaveResultDto(tripMapper.toDto(trip), "Trip updated successfully.");
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Trip trip = find(id);
        Map<String, Object> details = summary(trip);
        try {
            tripRepository.delete(trip);
            tripRepository.flush(); // surface foreign keys (invoices, income, revenues) here, not at commit
        } catch (DataIntegrityViolationException ex) {
            log.info("Trip {} not deleted, still referenced: {}", id, ex.getMostSpecificCause().getMessage());
            throw new DataInUseException("Trip is linked to invoices, income or revenue records and cannot be deleted.");
        }
        auditTrail.log("trip.deleted", "Trip", id, details);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripResponseDto> active() {
        return tripRepository.findByStatus(TripStatus.IN_PROGRESS, Sort.by("departureTime")).stream()
                .map(tripMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TripStatsResponseDto stats(Long customerId) {
        List<TripStatusTotals> rows = customerId == null
                ? tripRepository.totalsByStatus()
                : tripRepository.totalsByStatusForCustomer(customerId);
        TripStatsResponseDto stats = TripStatsResponseDto.builder()
                .totalRevenue(BigDecimal.ZERO)
                .totalFuelCost(BigDecimal.ZERO)
                .totalDistance(BigDecimal.ZERO)
                .build();
        for (TripStatusTotals row : rows) {
            long count = row.getTrips() == null ? 0 : row.getTrips();
            stats.setTotalTrips(stats.getTotalTrips() + count);
            if (row.getStatus() == null) {
                continue;
            }
            switch (row.getStatus()) {
                case SCHEDULED -> stats.setScheduled(count);
                case IN_PROGRESS -> stats.setInProgress(count);
                case COMPLETED -> stats.setCompleted(count);
                case CANCELLED -> stats.setCancelled(count);
            }
            if (row.getStatus() != TripStatus.CANCELLED) {
                stats.setTotalRevenue(MoneyUtil.add(stats.getTotalRevenue(), row.getTotalCost()));
                stats.setTotalFuelCost(MoneyUtil.add(stats.getTotalFuelCost(), row.getFuelCost()));
                stats.setTotalDistance(MoneyUtil.add(stats.getTotalDistance(), row.getDistance()));
            }
        }
        return stats;
    }

    private Trip find(Long id) {
        return tripRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Trip", id));
    }

    private Vehicle vehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
    }

    private Driver driver(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("The selected driver does not exist."));
    }

    private Customer customer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("The selected customer does not exist."));
    }

    private Map<String, Object> summary(Trip trip) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("trip_id", trip.getId());
        map.put("vehicle_id", trip.getVehicle() == null ? null : trip.getVehicle().getId());
        map.put("driver_id", trip.getDriver() == null ? null : trip.getDriver().getId());
        map.put("customer_id", trip.getCustomer() == null ? null : trip.getCustomer().getId());
        map.put("origin", trip.getOrigin());
        map.put("destination", trip.getDestination());
        map.put("departure_time", trip.getDepartureTime());
        map.put("arrival_time", trip.getArrivalTime());
        map.put("total_cost", trip.getTotalCost());
        map.put("status", trip.getStatus());
        return map;
    }
}
