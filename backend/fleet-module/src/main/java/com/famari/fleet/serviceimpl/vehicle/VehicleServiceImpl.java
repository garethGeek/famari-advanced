package com.famari.fleet.serviceimpl.vehicle;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.fleet.constants.FleetConstants;
import com.famari.fleet.dto.vehicle.TrailerRequestDto;
import com.famari.fleet.dto.vehicle.VehicleCreateRequestDto;
import com.famari.fleet.dto.vehicle.VehicleRequestDto;
import com.famari.fleet.dto.vehicle.VehicleResponseDto;
import com.famari.fleet.dto.vehicle.VehicleStatisticsDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import com.famari.fleet.mapper.vehicle.VehicleMapper;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.fleet.service.vehicle.VehicleService;
import com.famari.fleet.util.SortGuard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private static final String VEHICLE = "Vehicle";

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponseDto> search(String search, VehicleStatus status, VehicleType type,
                                           VehicleFuelType fuelType, Pageable pageable) {
        Specification<Vehicle> spec = Specification
                .where(SpecificationUtil.<Vehicle>search(search, "registrationNumber", "chassisNumber", "make", "model",
                        "engineNumber"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("type", type))
                .and(SpecificationUtil.equal("fuelType", fuelType));
        Pageable safe = SortGuard.restrict(pageable, FleetConstants.VEHICLE_SORT_FIELDS, "createdAt");
        return vehicleRepository.findAll(spec, safe).map(vehicleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(VehicleStatus status, VehicleType type) {
        Specification<Vehicle> spec = Specification.<Vehicle>where(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("type", type));
        return vehicleRepository.findAll(spec, Sort.by("registrationNumber")).stream()
                .map(vehicleMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponseDto getById(Long id) {
        Vehicle vehicle = find(id);
        return vehicleMapper.toDto(vehicle, statistics(vehicle));
    }

    @Override
    @Transactional
    public VehicleResponseDto create(VehicleCreateRequestDto request) {
        TrailerRequestDto trailerRequest = request.isRegisterTrailer() ? request.getTrailer() : null;
        if (trailerRequest != null) {
            requireDifferent(request.getRegistrationNumber(), trailerRequest.getRegistrationNumber(),
                    "The trailer registration number must be different from the vehicle registration number");
            requireDifferent(request.getChassisNumber(), trailerRequest.getChassisNumber(),
                    "The trailer chassis number must be different from the vehicle chassis number");
        }
        ensureUnique(request.getRegistrationNumber(), request.getChassisNumber(), null);

        Vehicle vehicle = new Vehicle();
        vehicleMapper.apply(request, vehicle);
        vehicleRepository.save(vehicle);
        auditTrail.log("vehicle.created", VEHICLE, vehicle.getId(), auditDetails(vehicle));

        if (trailerRequest != null) {
            ensureUnique(trailerRequest.getRegistrationNumber(), trailerRequest.getChassisNumber(), null);
            Vehicle trailer = vehicleRepository.save(vehicleMapper.toTrailer(trailerRequest));
            Map<String, Object> details = auditDetails(trailer);
            details.put("registered_with_vehicle_id", vehicle.getId());
            auditTrail.log("vehicle.created", VEHICLE, trailer.getId(), details);
        }
        return vehicleMapper.toDto(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponseDto update(Long id, VehicleRequestDto request) {
        Vehicle vehicle = find(id);
        ensureUnique(request.getRegistrationNumber(), request.getChassisNumber(), id);
        Map<String, Object> before = auditDetails(vehicle);
        vehicleMapper.apply(request, vehicle);
        vehicleRepository.save(vehicle);
        auditTrail.logChange("vehicle.updated", VEHICLE, vehicle.getId(), before, auditDetails(vehicle));
        return vehicleMapper.toDto(vehicle);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = find(id);
        long trips = vehicleRepository.countTrips(id);
        long fuelRecords = vehicleRepository.countFuelRecords(id);
        if (trips > 0 || fuelRecords > 0) {
            List<String> parts = new ArrayList<>();
            if (trips > 0) {
                parts.add(trips + " trip(s)");
            }
            if (fuelRecords > 0) {
                parts.add(fuelRecords + " fuel record(s)");
            }
            throw new DataInUseException("Vehicle " + vehicle.getRegistrationNumber()
                    + " cannot be deleted because it has " + String.join(" and ", parts)
                    + ". Set its status to Out of Service instead.");
        }
        auditTrail.log("vehicle.deleted", VEHICLE, vehicle.getId(), auditDetails(vehicle));
        vehicleRepository.delete(vehicle);
        // Flush here so a remaining reference (GPS data, job cards...) is reported as DATA_IN_USE by the handler.
        vehicleRepository.flush();
    }

    private Vehicle find(Long id) {
        return vehicleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(VEHICLE, id));
    }

    private VehicleStatisticsDto statistics(Vehicle vehicle) {
        Long id = vehicle.getId();
        int age = vehicle.getYear() == null ? 0 : Math.max(0, DateUtil.today().getYear() - vehicle.getYear());
        return VehicleStatisticsDto.builder()
                .ageYears(age)
                .totalTrips(vehicleRepository.countTrips(id))
                .fuelUsedLiters(vehicleRepository.sumFuelLiters(id))
                .fuelRecords(vehicleRepository.countFuelRecords(id))
                .maintenanceRecords(vehicleRepository.countMaintenanceRecords(id))
                .build();
    }

    private void ensureUnique(String registrationNumber, String chassisNumber, Long excludeId) {
        String registration = registrationNumber.trim();
        String chassis = chassisNumber.trim();
        boolean registrationTaken = excludeId == null
                ? vehicleRepository.existsByRegistrationNumberIgnoreCase(registration)
                : vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(registration, excludeId);
        if (registrationTaken) {
            throw new DuplicateResourceException("The registration number " + registration + " has already been taken");
        }
        boolean chassisTaken = excludeId == null
                ? vehicleRepository.existsByChassisNumberIgnoreCase(chassis)
                : vehicleRepository.existsByChassisNumberIgnoreCaseAndIdNot(chassis, excludeId);
        if (chassisTaken) {
            throw new DuplicateResourceException("The chassis number " + chassis + " has already been taken");
        }
    }

    private void requireDifferent(String vehicleValue, String trailerValue, String message) {
        if (vehicleValue != null && trailerValue != null && vehicleValue.trim().equalsIgnoreCase(trailerValue.trim())) {
            throw new BadRequestException(message);
        }
    }

    private Map<String, Object> auditDetails(Vehicle vehicle) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("registration_number", vehicle.getRegistrationNumber());
        details.put("chassis_number", vehicle.getChassisNumber());
        details.put("make", vehicle.getMake());
        details.put("model", vehicle.getModel());
        details.put("type", vehicle.getType());
        details.put("status", vehicle.getStatus());
        return details;
    }
}
