package com.famari.tracking.serviceimpl.gps;

import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.tracking.config.TrackingProperties;
import com.famari.tracking.dto.gps.GpsDataRequestDto;
import com.famari.tracking.dto.gps.GpsHistoryResponseDto;
import com.famari.tracking.dto.gps.GpsReceiptDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.gps.GpsData;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import com.famari.tracking.mapper.gps.GpsDataMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.gps.GpsDataRepository;
import com.famari.tracking.service.fuelsensor.FuelSensorService;
import com.famari.tracking.service.gps.GpsDataService;
import com.famari.tracking.util.GeoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class GpsDataServiceImpl implements GpsDataService {

    private final TrackingDeviceRepository deviceRepository;
    private final GpsDataRepository gpsDataRepository;
    private final VehicleRepository vehicleRepository;
    private final FuelSensorService fuelSensorService;
    private final GpsDataMapper gpsDataMapper;
    private final TrackingProperties properties;

    @Override
    @Transactional
    public GpsReceiptDto receive(GpsDataRequestDto request) {
        String deviceId = request.getDeviceId().trim();
        // PHP: TrackingDevice::where('device_id', $deviceId)->first(), 404 "Device not found"
        TrackingDevice device = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        if (device.getStatus() != TrackingDeviceStatus.ACTIVE) {
            throw new InvalidStateException("Tracking device " + deviceId + " is not active");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime gpsTime = request.getGpsTime() != null ? request.getGpsTime() : now;
        if (gpsTime.isAfter(now.plusMinutes(properties.getMaxFutureSkewMinutes()))) {
            throw new BadRequestException("gps_time is in the future; check the device clock");
        }
        boolean validFix = request.getValidFix() == null || request.getValidFix();

        GpsData gps = new GpsData();
        gps.setTrackingDevice(device);
        gps.setVehicle(device.getVehicle());
        gps.setLatitude(request.getLatitude());
        gps.setLongitude(request.getLongitude());
        gps.setSpeed(request.getSpeed() == null ? 0 : request.getSpeed());
        gps.setHeading(request.getHeading());
        gps.setAltitude(request.getAltitude());
        gps.setSatellites(request.getSatellites());
        gps.setHdop(request.getHdop());
        gps.setValidFix(validFix);
        gps.setAddress(StringUtil.trimToNull(request.getAddress()));
        gps.setGpsTime(gpsTime);
        gps.setOdometer(request.getOdometer());
        gps.setFuelLevel(request.getFuelLevel());
        gps.setFuelConsumed(request.getFuelConsumed());
        gps.setEngineHours(request.getEngineHours());
        gps.setIgnition(request.getIgnition());
        gps.setIoData(request.getIoData() == null || request.getIoData().isEmpty() ? null : JsonUtil.toJson(request.getIoData()));
        gps.setRawData(JsonUtil.toJson(request));

        FuelSensorService.FuelLevelUpdate fuel = fuelSensorService.updateFromDevice(device, request.getAnalogInputs(), request.getFuelLevel());
        if (gps.getFuelLevel() == null && fuel.firstLevel() != null) {
            gps.setFuelLevel(fuel.firstLevel());
        }
        gpsDataRepository.save(gps);

        // PHP: update device last communication and last position
        device.setLastCommunication(now);
        device.setIsOnline(true);
        if (validFix) {
            // A message without a GPS fix still proves the device is alive, but must not move the vehicle on the map
            device.setLastLatitude(gps.getLatitude());
            device.setLastLongitude(gps.getLongitude());
            device.setLastSpeed(gps.getSpeed());
            if (gps.getAddress() != null) {
                device.setLastAddress(gps.getAddress());
            }
        }

        return GpsReceiptDto.builder()
                .gpsDataId(gps.getId())
                .deviceId(device.getDeviceId())
                .vehicleId(device.getVehicle() == null ? null : device.getVehicle().getId())
                .gpsTime(gpsTime)
                .receivedAt(now)
                .fuelSensorsUpdated(fuel.sensorsUpdated())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public GpsHistoryResponseDto history(Long vehicleId, Long trackingDeviceId, LocalDateTime from, LocalDateTime to,
                                         boolean validOnly, Integer limit) {
        if (vehicleId == null && trackingDeviceId == null) {
            throw new BadRequestException("Give a vehicleId or a trackingDeviceId");
        }
        LocalDateTime end = to != null ? to : LocalDateTime.now();
        LocalDateTime start = from != null ? from : end.minusHours(24);
        if (!start.isBefore(end)) {
            throw new BadRequestException("'from' must be before 'to'");
        }
        if (Duration.between(start, end).compareTo(Duration.ofDays(properties.getMaxHistoryDays())) > 0) {
            throw new BadRequestException("The time range cannot be longer than " + properties.getMaxHistoryDays() + " days");
        }
        int max = properties.getMaxHistoryPoints();
        int size = limit == null ? max : Math.min(Math.max(limit, 1), max);
        Pageable page = PageRequest.of(0, size);

        List<GpsData> points;
        long total;
        Vehicle vehicle;
        TrackingDevice device = null;
        if (trackingDeviceId != null) {
            device = deviceRepository.findWithVehicleById(trackingDeviceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tracking device", trackingDeviceId));
            vehicle = device.getVehicle();
            if (vehicleId != null && (vehicle == null || !Objects.equals(vehicle.getId(), vehicleId))) {
                throw new BadRequestException("The tracking device is not installed in the selected vehicle");
            }
            total = gpsDataRepository.countDeviceTrack(trackingDeviceId, start, end, validOnly);
            points = total == 0 ? List.of() : gpsDataRepository.findDeviceTrack(trackingDeviceId, start, end, validOnly, page);
        } else {
            vehicle = vehicleRepository.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
            total = gpsDataRepository.countVehicleTrack(vehicleId, start, end, validOnly);
            points = total == 0 ? List.of() : gpsDataRepository.findVehicleTrack(vehicleId, start, end, validOnly, page);
        }

        return GpsHistoryResponseDto.builder()
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .trackingDeviceId(device == null ? null : device.getId())
                .deviceId(device == null ? null : device.getDeviceId())
                .from(start)
                .to(end)
                .totalPoints(total)
                .truncated(total > points.size())
                .stats(gpsDataMapper.toStats(GeoUtil.stats(points)))
                .points(points.stream().map(gpsDataMapper::toPoint).toList())
                .build();
    }
}
