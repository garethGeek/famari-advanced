package com.famari.hr.serviceimpl.zkteco;

import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import com.famari.hr.repository.zkteco.ZktecoDeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Names of the devices that produced attendance rows (attendances.device_id holds
 * zkteco_devices.device_id, not a foreign key), resolved with one query per page.
 */
@Component
@RequiredArgsConstructor
public class DeviceNameResolver {

    private final ZktecoDeviceRepository deviceRepository;

    public Map<String, String> namesFor(Collection<Attendance> rows) {
        Set<String> ids = rows.stream().map(Attendance::getDeviceId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Map.of();
        }
        return deviceRepository.findByDeviceIdIn(ids).stream()
                .collect(Collectors.toMap(ZktecoDevice::getDeviceId, ZktecoDevice::getName, (a, b) -> a));
    }
}
