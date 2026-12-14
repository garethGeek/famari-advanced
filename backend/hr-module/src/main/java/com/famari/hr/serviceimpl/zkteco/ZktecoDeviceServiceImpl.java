package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceDetailDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceRequestDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceResponseDto;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import com.famari.hr.mapper.attendance.AttendanceMapper;
import com.famari.hr.mapper.zkteco.ZktecoDeviceMapper;
import com.famari.hr.repository.attendance.AttendanceRepository;
import com.famari.hr.repository.zkteco.ZktecoDeviceRepository;
import com.famari.hr.service.zkteco.ZktecoDeviceService;
import com.famari.hr.util.HrPaging;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ZktecoDeviceServiceImpl implements ZktecoDeviceService {

    private static final int DEFAULT_PORT = 4370;
    private static final Sort ATTENDANCE_SORT = Sort.by(Sort.Order.desc("attendanceDate"), Sort.Order.desc("checkInTime"));

    private final ZktecoDeviceRepository deviceRepository;
    private final AttendanceRepository attendanceRepository;
    private final ZktecoDeviceMapper deviceMapper;
    private final AttendanceMapper attendanceMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public List<ZktecoDeviceResponseDto> list() {
        return deviceRepository.findAllByOrderByCreatedAtDesc().stream().map(deviceMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ZktecoDeviceResponseDto getById(Long id) {
        return deviceMapper.toDto(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ZktecoDeviceDetailDto detail(Long id) {
        ZktecoDevice device = find(id);
        String key = device.getDeviceId();
        LocalDate today = LocalDate.now();
        List<Attendance> recent = attendanceRepository.findTop20ByDeviceIdOrderByAttendanceDateDescCheckInTimeDesc(key);
        Map<String, String> names = Map.of(key, device.getName());
        return ZktecoDeviceDetailDto.builder()
                .device(deviceMapper.toDto(device))
                .totalRecords(attendanceRepository.countByDeviceId(key))
                .todayRecords(attendanceRepository.countByDeviceIdAndAttendanceDate(key, today))
                .checkInsToday(attendanceRepository.countByDeviceIdAndAttendanceDateAndCheckInTimeIsNotNull(key, today))
                .checkOutsToday(attendanceRepository.countByDeviceIdAndAttendanceDateAndCheckOutTimeIsNotNull(key, today))
                .recentAttendances(recent.stream().map(a -> attendanceMapper.toDto(a, names)).toList())
                .build();
    }

    @Override
    @Transactional
    public ZktecoDeviceResponseDto create(ZktecoDeviceRequestDto request) {
        String ip = request.getIpAddress().trim();
        String deviceId = StringUtil.trimToNull(request.getDeviceId());
        if (deviceId == null) {
            deviceId = generateDeviceId(ip);
        } else if (deviceRepository.existsByDeviceId(deviceId)) {
            throw new DuplicateResourceException("The device ID has already been taken");
        }
        String serial = request.getSerialNumber().trim();
        if (deviceRepository.existsBySerialNumber(serial)) {
            throw new DuplicateResourceException("The serial number has already been taken");
        }
        ZktecoDevice device = new ZktecoDevice();
        device.setDeviceId(deviceId);
        device.setSerialNumber(serial);
        apply(device, request, ip);
        deviceRepository.save(device);

        auditTrail.log("zkteco_device.created", "ZktecoDevice", device.getId(), snapshot(device));
        return deviceMapper.toDto(device);
    }

    @Override
    @Transactional
    public ZktecoDeviceResponseDto update(Long id, ZktecoDeviceRequestDto request) {
        ZktecoDevice device = find(id);
        String deviceId = StringUtil.trimToNull(request.getDeviceId());
        if (deviceId == null) {
            throw new BadRequestException("Device ID is required");
        }
        if (deviceRepository.existsByDeviceIdAndIdNot(deviceId, id)) {
            throw new DuplicateResourceException("The device ID has already been taken");
        }
        String serial = request.getSerialNumber().trim();
        if (deviceRepository.existsBySerialNumberAndIdNot(serial, id)) {
            throw new DuplicateResourceException("The serial number has already been taken");
        }
        Map<String, Object> before = snapshot(device);
        if (!deviceId.equals(device.getDeviceId())) {
            // attendances.device_id stores the device code: keep existing rows linked to this device
            attendanceRepository.renameDeviceId(device.getDeviceId(), deviceId);
        }
        device.setDeviceId(deviceId);
        device.setSerialNumber(serial);
        apply(device, request, request.getIpAddress().trim());
        deviceRepository.save(device);

        auditTrail.logChange("zkteco_device.updated", "ZktecoDevice", id, before, snapshot(device));
        return deviceMapper.toDto(device);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ZktecoDevice device = find(id);
        int removed = attendanceRepository.deleteByDeviceId(device.getDeviceId());
        deviceRepository.delete(device);
        deviceRepository.flush();
        Map<String, Object> details = snapshot(device);
        details.put("attendance_records_deleted", removed);
        auditTrail.log("zkteco_device.deleted", "ZktecoDevice", id, details);
    }

    @Override
    @Transactional
    public ZktecoDeviceResponseDto toggleStatus(Long id) {
        ZktecoDevice device = find(id);
        device.setIsActive(!Boolean.TRUE.equals(device.getIsActive()));
        deviceRepository.save(device);
        auditTrail.log(Boolean.TRUE.equals(device.getIsActive()) ? "zkteco_device.enabled" : "zkteco_device.disabled",
                "ZktecoDevice", id, Map.of("name", device.getName()));
        return deviceMapper.toDto(device);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponseDto> attendance(Long id, int page, int size) {
        ZktecoDevice device = find(id);
        Map<String, String> names = Map.of(device.getDeviceId(), device.getName());
        return attendanceRepository.findByDeviceId(device.getDeviceId(), HrPaging.sorted(page, size, ATTENDANCE_SORT))
                .map(a -> attendanceMapper.toDto(a, names));
    }

    // ------------------------------------------------------------------ helpers

    private ZktecoDevice find(Long id) {
        return deviceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("ZKTeco device", id));
    }

    /** DEV_{ip with dots/colons as underscores}_{unix seconds} (PHP store), made unique if needed. */
    private String generateDeviceId(String ip) {
        String base = "DEV_" + ip.replace('.', '_').replace(':', '_') + "_" + Instant.now().getEpochSecond();
        String candidate = base;
        int suffix = 1;
        while (deviceRepository.existsByDeviceId(candidate)) {
            candidate = base + "_" + suffix++;
        }
        return candidate;
    }

    private static void apply(ZktecoDevice d, ZktecoDeviceRequestDto r, String ip) {
        d.setName(r.getName().trim());
        d.setIpAddress(ip);
        d.setPort(r.getPort() == null ? DEFAULT_PORT : r.getPort());
        d.setLocation(StringUtil.trimToNull(r.getLocation()));
        d.setModel(StringUtil.trimToNull(r.getModel()));
        d.setNotes(StringUtil.trimToNull(r.getNotes()));
        d.setIsActive(r.getIsActive() == null || r.getIsActive());
    }

    private static Map<String, Object> snapshot(ZktecoDevice d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", d.getName());
        m.put("device_id", d.getDeviceId());
        m.put("serial_number", d.getSerialNumber());
        m.put("ip_address", d.getIpAddress());
        m.put("port", d.getPort());
        m.put("location", d.getLocation());
        m.put("model", d.getModel());
        m.put("is_active", d.getIsActive());
        return m;
    }
}
