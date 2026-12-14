package com.famari.tracking.serviceimpl.dashboard;

import com.famari.common.util.SpecificationUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.tracking.dto.dashboard.OnlineDeviceDto;
import com.famari.tracking.dto.dashboard.TrackingDashboardResponseDto;
import com.famari.tracking.dto.dashboard.TrackingStatsDto;
import com.famari.tracking.dto.dashboard.VehicleTrackingStatusDto;
import com.famari.tracking.entity.device.TrackingDevice;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.famari.tracking.repository.device.TrackingDeviceRepository;
import com.famari.tracking.repository.fuelsensor.FuelSensorRepository;
import com.famari.tracking.repository.vehicletrip.VehicleTripRepository;
import com.famari.tracking.service.dashboard.TrackingDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingDashboardServiceImpl implements TrackingDashboardService {

    private final VehicleRepository vehicleRepository;
    private final TrackingDeviceRepository deviceRepository;
    private final FuelSensorRepository fuelSensorRepository;
    private final VehicleTripRepository tripRepository;
    private final TrackingDeviceMapper deviceMapper;

    @Override
    @Transactional(readOnly = true)
    public TrackingDashboardResponseDto getDashboard() {
        LocalDateTime cutoff = deviceMapper.onlineCutoff();
        TrackingStatsDto stats = TrackingStatsDto.builder()
                .totalVehicles(vehicleRepository.count())
                .trackedVehicles(deviceRepository.countTrackedVehicles())
                .onlineDevices(deviceRepository.countByLastCommunicationGreaterThanEqual(cutoff))
                .activeTrips(tripRepository.countByStatus(VehicleTripStatus.ONGOING))
                .build();
        List<OnlineDeviceDto> online = deviceRepository
                .findByLastCommunicationGreaterThanEqualOrderByLastCommunicationDesc(cutoff).stream()
                .map(deviceMapper::toOnlineDevice)
                .toList();
        return TrackingDashboardResponseDto.builder().stats(stats).onlineDevices(online).build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleTrackingStatusDto> vehicleStatuses(String search, Pageable pageable) {
        Specification<Vehicle> spec = SpecificationUtil.search(search, "registrationNumber", "make", "model");
        Page<Vehicle> vehicles = vehicleRepository.findAll(spec, pageable);
        List<Long> ids = vehicles.getContent().stream().map(Vehicle::getId).toList();
        if (ids.isEmpty()) {
            return vehicles.map(v -> deviceMapper.toVehicleStatus(v, null, null, false));
        }
        // One query each for the devices and sensors of the page (no N+1)
        Map<Long, TrackingDevice> devices = deviceRepository.findByVehicleIdIn(ids).stream()
                .collect(Collectors.toMap(d -> d.getVehicle().getId(), d -> d, lowestId(TrackingDevice::getId)));
        Map<Long, List<FuelSensor>> sensors = fuelSensorRepository.findByVehicleIdInOrderByIdAsc(ids).stream()
                .collect(Collectors.groupingBy(s -> s.getVehicle().getId(), LinkedHashMap::new, Collectors.toList()));
        return vehicles.map(v -> {
            List<FuelSensor> vehicleSensors = sensors.get(v.getId());
            FuelSensor first = vehicleSensors == null || vehicleSensors.isEmpty() ? null : vehicleSensors.get(0);
            return deviceMapper.toVehicleStatus(v, devices.get(v.getId()), first, first != null);
        });
    }

    private static <T> BinaryOperator<T> lowestId(java.util.function.Function<T, Long> id) {
        return (a, b) -> id.apply(a) <= id.apply(b) ? a : b;
    }
}
