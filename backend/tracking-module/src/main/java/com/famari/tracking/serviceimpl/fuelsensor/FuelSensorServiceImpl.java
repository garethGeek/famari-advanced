package com.famari.tracking.serviceimpl.fuelsensor;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.fuelsensor.FuelSensorRequestDto;
import com.famari.tracking.dto.fuelsensor.FuelSensorResponseDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import com.famari.tracking.mapper.fuelsensor.FuelSensorMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.fuelsensor.FuelSensorRepository;
import com.famari.tracking.service.fuelsensor.FuelSensorService;
import com.famari.tracking.util.FuelLevelUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class FuelSensorServiceImpl implements FuelSensorService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final FuelSensorRepository fuelSensorRepository;
    private final TrackingDeviceRepository deviceRepository;
    private final VehicleRepository vehicleRepository;
    private final FuelSensorMapper fuelSensorMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<FuelSensorResponseDto> search(String search, Long vehicleId, FuelSensorStatus status, String sensorType,
                                              Pageable pageable) {
        Specification<FuelSensor> spec = Specification
                .where(SpecificationUtil.<FuelSensor>search(search, "sensorId", "vehicle.registrationNumber",
                        "vehicle.make", "vehicle.model"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("sensorType", StringUtil.trimToNull(sensorType)))
                .and((root, query, cb) -> vehicleId == null ? null : cb.equal(root.get("vehicle").get("id"), vehicleId));
        return fuelSensorRepository.findAll(spec, pageable).map(fuelSensorMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FuelSensorResponseDto getById(Long id) {
        return fuelSensorMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public FuelSensorResponseDto create(FuelSensorRequestDto request) {
        String sensorId = request.getSensorId().trim();
        if (fuelSensorRepository.existsBySensorIdIgnoreCase(sensorId)) {
            throw new DuplicateResourceException("The sensor id has already been taken.");
        }
        FuelSensor sensor = new FuelSensor();
        apply(sensor, request, sensorId);
        sensor.setStatus(request.getStatus() == null ? FuelSensorStatus.ACTIVE : request.getStatus());
        fuelSensorRepository.save(sensor);

        auditTrail.log("fuel_sensor.created", TrackingConstants.AUDIT_FUEL_SENSOR, sensor.getId(), details(sensor));
        return fuelSensorMapper.toDto(sensor);
    }

    @Override
    @Transactional
    public FuelSensorResponseDto update(Long id, FuelSensorRequestDto request) {
        FuelSensor sensor = find(id);
        String sensorId = request.getSensorId().trim();
        if (fuelSensorRepository.existsBySensorIdIgnoreCaseAndIdNot(sensorId, id)) {
            throw new DuplicateResourceException("The sensor id has already been taken.");
        }
        Map<String, Object> before = details(sensor);
        apply(sensor, request, sensorId);
        if (request.getStatus() != null) {
            sensor.setStatus(request.getStatus());
        }
        // Keep the litres in line with the level when the tank size changes
        if (sensor.getCurrentLevel() != null) {
            sensor.setCurrentLiters(FuelLevelUtil.levelToLiters(sensor.getCurrentLevel(), sensor.getTankCapacity()));
        }
        fuelSensorRepository.save(sensor);

        auditTrail.logChange("fuel_sensor.updated", TrackingConstants.AUDIT_FUEL_SENSOR, sensor.getId(), before, details(sensor));
        return fuelSensorMapper.toDto(sensor);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FuelSensor sensor = find(id);
        Map<String, Object> details = details(sensor);
        fuelSensorRepository.delete(sensor);
        auditTrail.log("fuel_sensor.deleted", TrackingConstants.AUDIT_FUEL_SENSOR, id, details);
    }

    @Override
    @Transactional
    public FuelLevelUpdate updateFromDevice(TrackingDevice device, Map<String, BigDecimal> analogInputs, BigDecimal reportedLevel) {
        List<FuelSensor> sensors = fuelSensorRepository.findByTrackingDeviceIdAndStatus(device.getId(), FuelSensorStatus.ACTIVE);
        if (sensors.isEmpty()) {
            return new FuelLevelUpdate(0, null);
        }
        Map<Integer, BigDecimal> voltages = inputVoltages(analogInputs);
        LocalDateTime now = LocalDateTime.now();
        int updated = 0;
        BigDecimal firstLevel = null;
        for (FuelSensor sensor : sensors) {
            BigDecimal level = null;
            if (sensor.getInputNumber() != null) {
                BigDecimal voltage = voltages.get(sensor.getInputNumber());
                if (voltage != null) {
                    level = FuelLevelUtil.voltageToLevel(voltage, sensor.getMinVoltage(), sensor.getMaxVoltage(),
                            fuelSensorMapper.calibration(sensor));
                }
            } else if (reportedLevel != null) {
                level = reportedLevel.max(BigDecimal.ZERO).min(HUNDRED).setScale(2, RoundingMode.HALF_UP);
            }
            if (level == null) {
                continue;
            }
            // PHP FuelSensor::updateFuelLevel
            sensor.setCurrentLevel(level);
            sensor.setCurrentLiters(FuelLevelUtil.levelToLiters(level, sensor.getTankCapacity()));
            sensor.setLastReading(now);
            updated++;
            if (firstLevel == null) {
                firstLevel = level;
            }
        }
        return new FuelLevelUpdate(updated, firstLevel);
    }

    private FuelSensor find(Long id) {
        return fuelSensorRepository.findWithRelationsById(id).orElseThrow(() -> new ResourceNotFoundException("Fuel sensor", id));
    }

    private void apply(FuelSensor sensor, FuelSensorRequestDto request, String sensorId) {
        if (request.getMinVoltage().compareTo(request.getMaxVoltage()) >= 0) {
            throw new BadRequestException("Minimum voltage must be less than maximum voltage.");
        }
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        TrackingDevice device = null;
        if (request.getTrackingDeviceId() != null) {
            device = deviceRepository.findWithVehicleById(request.getTrackingDeviceId())
                    .orElseThrow(() -> new BadRequestException("The selected tracking device does not exist."));
            if (device.getVehicle() != null && !Objects.equals(device.getVehicle().getId(), vehicle.getId())) {
                throw new BadRequestException("The selected tracking device is installed in another vehicle ("
                        + device.getVehicle().getRegistrationNumber() + ").");
            }
        }
        sensor.setVehicle(vehicle);
        sensor.setTrackingDevice(device);
        sensor.setSensorId(sensorId);
        sensor.setSensorType(request.getSensorType().trim().toLowerCase(Locale.ROOT));
        sensor.setInputNumber(request.getInputNumber());
        sensor.setTankCapacity(request.getTankCapacity());
        sensor.setMinVoltage(request.getMinVoltage());
        sensor.setMaxVoltage(request.getMaxVoltage());
        sensor.setCalibrationTable(fuelSensorMapper.calibrationJson(request.getCalibrationTable()));
        sensor.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /** Analog input keys may be "1", "ain1", "AIN1" or "analog_1": the digits give the input number. */
    private static Map<Integer, BigDecimal> inputVoltages(Map<String, BigDecimal> analogInputs) {
        Map<Integer, BigDecimal> voltages = new HashMap<>();
        if (analogInputs == null) {
            return voltages;
        }
        analogInputs.forEach((key, value) -> {
            if (key == null || value == null) {
                return;
            }
            String digits = key.replaceAll("\\D", "");
            if (!digits.isEmpty() && digits.length() <= 3) {
                voltages.put(Integer.parseInt(digits), value);
            }
        });
        return voltages;
    }

    private static Map<String, Object> details(FuelSensor sensor) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("sensor_id", sensor.getSensorId());
        details.put("vehicle_id", sensor.getVehicle() == null ? null : sensor.getVehicle().getId());
        details.put("tracking_device_id", sensor.getTrackingDevice() == null ? null : sensor.getTrackingDevice().getId());
        details.put("sensor_type", sensor.getSensorType());
        details.put("tank_capacity", sensor.getTankCapacity());
        details.put("status", sensor.getStatus());
        return details;
    }
}
