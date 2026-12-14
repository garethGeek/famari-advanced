package com.famari.tracking.serviceimpl.device;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.device.TrackingDeviceRequestDto;
import com.famari.tracking.dto.device.TrackingDeviceResponseDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.fuelsensor.FuelSensorRepository;
import com.famari.tracking.repository.gps.GpsDataRepository;
import com.famari.tracking.repository.vehicletrip.VehicleTripRepository;
import com.famari.tracking.service.device.TrackingDeviceService;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingDeviceServiceImpl implements TrackingDeviceService {

    private final TrackingDeviceRepository deviceRepository;
    private final GpsDataRepository gpsDataRepository;
    private final FuelSensorRepository fuelSensorRepository;
    private final VehicleTripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final TrackingDeviceMapper deviceMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<TrackingDeviceResponseDto> search(String search, TrackingDeviceStatus status, String deviceType,
                                                  Long vehicleId, Pageable pageable) {
        Specification<TrackingDevice> spec = Specification
                .where(SpecificationUtil.<TrackingDevice>search(search, "deviceId", "deviceModel", "simCardNumber",
                        "phoneNumber", "vehicle.registrationNumber"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("deviceType", StringUtil.trimToNull(deviceType)))
                .and(vehicleIdEquals(vehicleId));
        return deviceRepository.findAll(spec, pageable).map(deviceMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(TrackingDeviceStatus status, Long vehicleId) {
        Specification<TrackingDevice> spec = Specification
                .where(SpecificationUtil.<TrackingDevice>equal("status", status))
                .and(vehicleIdEquals(vehicleId));
        return deviceRepository.findAll(spec, Sort.by("deviceId")).stream()
                .map(deviceMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> unassignedVehicles() {
        Specification<Vehicle> withoutDevice = (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<TrackingDevice> device = sub.from(TrackingDevice.class);
            sub.select(device.get("id")).where(cb.equal(device.get("vehicle"), root));
            return cb.not(cb.exists(sub));
        };
        return vehicleRepository.findAll(withoutDevice, Sort.by("registrationNumber")).stream()
                .map(v -> new LookupDto(v.getId(),
                        TrackingDeviceMapper.vehicleName(v) + (v.getYear() == null ? "" : " (" + v.getYear() + ")"),
                        v.getRegistrationNumber()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingDeviceResponseDto getById(Long id) {
        return deviceMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public TrackingDeviceResponseDto create(TrackingDeviceRequestDto request) {
        String deviceId = request.getDeviceId().trim();
        if (deviceRepository.existsByDeviceIdIgnoreCase(deviceId)) {
            throw new DuplicateResourceException("The device id has already been taken.");
        }
        Vehicle vehicle = resolveVehicle(request.getVehicleId(), null);
        TrackingDevice device = new TrackingDevice();
        apply(device, request, deviceId, vehicle);
        device.setStatus(request.getStatus() == null ? TrackingDeviceStatus.ACTIVE : request.getStatus());
        deviceRepository.save(device);

        auditTrail.log("tracking_device.created", TrackingConstants.AUDIT_DEVICE, device.getId(), details(device));
        return deviceMapper.toDto(device);
    }

    @Override
    @Transactional
    public TrackingDeviceResponseDto update(Long id, TrackingDeviceRequestDto request) {
        TrackingDevice device = find(id);
        String deviceId = request.getDeviceId().trim();
        if (deviceRepository.existsByDeviceIdIgnoreCaseAndIdNot(deviceId, id)) {
            throw new DuplicateResourceException("The device id has already been taken.");
        }
        Vehicle vehicle = resolveVehicle(request.getVehicleId(), id);
        Map<String, Object> before = details(device);
        apply(device, request, deviceId, vehicle);
        if (request.getStatus() != null) {
            device.setStatus(request.getStatus());
        }
        deviceRepository.save(device);

        auditTrail.logChange("tracking_device.updated", TrackingConstants.AUDIT_DEVICE, device.getId(), before, details(device));
        return deviceMapper.toDto(device);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TrackingDevice device = find(id);
        Map<String, Object> details = details(device);
        // PHP foreign keys: gps_data and fuel_sensors ON DELETE CASCADE, vehicle_trips ON DELETE SET NULL
        int gpsRows = gpsDataRepository.deleteByTrackingDeviceId(id);
        int sensors = fuelSensorRepository.deleteByTrackingDeviceId(id);
        int trips = tripRepository.detachTrackingDevice(id);
        deviceRepository.delete(device);

        details.put("deleted_gps_records", gpsRows);
        details.put("deleted_fuel_sensors", sensors);
        details.put("unlinked_trips", trips);
        auditTrail.log("tracking_device.deleted", TrackingConstants.AUDIT_DEVICE, id, details);
        log.info("Tracking device {} deleted with {} GPS records and {} fuel sensors", details.get("device_id"), gpsRows, sensors);
    }

    private TrackingDevice find(Long id) {
        return deviceRepository.findWithVehicleById(id).orElseThrow(() -> new ResourceNotFoundException("Tracking device", id));
    }

    /** The vehicle must exist and must not carry another device (PHP unique:tracking_devices,vehicle_id). */
    private Vehicle resolveVehicle(Long vehicleId, Long currentDeviceId) {
        if (vehicleId == null) {
            return null;
        }
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        boolean taken = currentDeviceId == null
                ? deviceRepository.existsByVehicleId(vehicleId)
                : deviceRepository.existsByVehicleIdAndIdNot(vehicleId, currentDeviceId);
        if (taken) {
            throw new DuplicateResourceException("The vehicle " + vehicle.getRegistrationNumber() + " already has a tracking device.");
        }
        return vehicle;
    }

    private void apply(TrackingDevice device, TrackingDeviceRequestDto request, String deviceId, Vehicle vehicle) {
        device.setDeviceId(deviceId);
        device.setDeviceType(request.getDeviceType().trim().toLowerCase(Locale.ROOT));
        device.setDeviceModel(StringUtil.trimToNull(request.getDeviceModel()));
        device.setSimCardNumber(StringUtil.trimToNull(request.getSimCardNumber()));
        device.setPhoneNumber(StringUtil.trimToNull(request.getPhoneNumber()));
        device.setVehicle(vehicle);
        device.setConfiguration(normalizeConfiguration(request.getConfiguration()));
        device.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /** Configuration must be a JSON object (PHP casts the column to an array). Stored compact. */
    private static String normalizeConfiguration(String text) {
        String value = StringUtil.trimToNull(text);
        if (value == null) {
            return null;
        }
        Object parsed;
        try {
            parsed = JsonUtil.fromJson(value, Object.class);
        } catch (BadRequestException ex) {
            throw new BadRequestException("Configuration must be valid JSON.");
        }
        if (!(parsed instanceof Map<?, ?>)) {
            throw new BadRequestException("Configuration must be a JSON object, e.g. {\"interval\": 30}.");
        }
        return JsonUtil.toJson(parsed);
    }

    private static Specification<TrackingDevice> vehicleIdEquals(Long vehicleId) {
        return (root, query, cb) -> vehicleId == null ? null : cb.equal(root.get("vehicle").get("id"), vehicleId);
    }

    private static Map<String, Object> details(TrackingDevice device) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("device_id", device.getDeviceId());
        details.put("device_type", device.getDeviceType());
        details.put("vehicle_id", device.getVehicle() == null ? null : device.getVehicle().getId());
        details.put("status", device.getStatus());
        return details;
    }
}
