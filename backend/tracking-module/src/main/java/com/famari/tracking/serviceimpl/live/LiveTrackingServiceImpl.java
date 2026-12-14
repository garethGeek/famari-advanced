package com.famari.tracking.serviceimpl.live;

import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.tracking.dto.live.LivePositionDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.entity.gps.GpsData;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.fuelsensor.FuelSensorRepository;
import com.famari.tracking.repository.gps.GpsDataRepository;
import com.famari.tracking.service.live.LiveTrackingService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LiveTrackingServiceImpl implements LiveTrackingService {

    private final TrackingDeviceRepository deviceRepository;
    private final GpsDataRepository gpsDataRepository;
    private final FuelSensorRepository fuelSensorRepository;
    private final TrackingDeviceMapper deviceMapper;

    @Override
    @Transactional(readOnly = true)
    public List<LivePositionDto> positions(boolean onlineOnly, Long vehicleId) {
        LocalDateTime cutoff = deviceMapper.onlineCutoff();
        Specification<TrackingDevice> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (vehicleId != null) {
                predicates.add(cb.equal(root.get("vehicle").get("id"), vehicleId));
            }
            if (onlineOnly) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("lastCommunication"), cutoff));
            }
            return predicates.isEmpty() ? null : cb.and(predicates.toArray(Predicate[]::new));
        };
        List<TrackingDevice> devices = deviceRepository.findAll(spec, Sort.by("id"));
        if (devices.isEmpty()) {
            return List.of();
        }

        // Latest GPS record of every device in one query
        List<Long> deviceIds = devices.stream().map(TrackingDevice::getId).toList();
        Map<Long, GpsData> latest = gpsDataRepository.findLatestForDevices(deviceIds).stream()
                .collect(Collectors.toMap(g -> g.getTrackingDevice().getId(), g -> g, (a, b) -> a));

        // First fuel sensor of every vehicle in one query
        List<Long> vehicleIds = devices.stream()
                .map(TrackingDevice::getVehicle)
                .filter(Objects::nonNull)
                .map(Vehicle::getId)
                .distinct()
                .toList();
        Map<Long, FuelSensor> firstSensor = vehicleIds.isEmpty() ? Map.of()
                : fuelSensorRepository.findByVehicleIdInOrderByIdAsc(vehicleIds).stream()
                        .collect(Collectors.toMap(s -> s.getVehicle().getId(), s -> s, (a, b) -> a));

        return devices.stream()
                .sorted(Comparator.comparing(LiveTrackingServiceImpl::registration, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(TrackingDevice::getDeviceId))
                .map(d -> deviceMapper.toLivePosition(d, latest.get(d.getId()),
                        d.getVehicle() == null ? null : firstSensor.get(d.getVehicle().getId())))
                .toList();
    }

    private static String registration(TrackingDevice device) {
        return device.getVehicle() == null ? null : device.getVehicle().getRegistrationNumber();
    }
}
