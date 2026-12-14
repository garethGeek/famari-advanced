package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.hr.dto.zkteco.BiometricCredentialsDto;
import com.famari.hr.dto.zkteco.DeviceUserDto;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import com.famari.hr.mapper.employee.EmployeeMapper;
import com.famari.hr.repository.attendance.AttendanceRepository;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.hr.repository.zkteco.ZktecoDeviceRepository;
import com.famari.hr.service.zkteco.ZkAttendanceLog;
import com.famari.hr.service.zkteco.ZkUser;
import com.famari.hr.util.AttendanceCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Database side of the device operations. Each method is one short transaction, so no transaction
 * stays open while a device is being read or written.
 */
@Component
@RequiredArgsConstructor
public class ZktecoSyncStore {

    /** Punch states: 0 check-in, 3 break-in, 4 overtime-in / 1 check-out, 2 break-out, 5 overtime-out. */
    private static final Set<Integer> IN_PUNCHES = Set.of(0, 3, 4);
    private static final Set<Integer> OUT_PUNCHES = Set.of(1, 2, 5);
    private static final int MAX_REPORTED_ERRORS = 10;

    private final ZktecoDeviceRepository deviceRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final BiometricCredentialGenerator credentialGenerator;

    /** A user to write to a device, with the credentials saved on the employee. */
    public record UserCandidate(Long employeeId, String name, int biometricId, String cardNumber, String password) {
    }

    /** Outcome of saving the punches of one device. */
    public record ImportCounts(int newRecords, int updatedRecords, int skippedRecords, List<String> errors) {
    }

    /** Outcome of matching device users with employees. */
    public record UserMatch(int updatedUsers, List<DeviceUserDto> unmatchedUsers) {
    }

    // ------------------------------------------------------------------ devices

    @Transactional(readOnly = true)
    public ZktecoDevice device(Long id) {
        return deviceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("ZKTeco device", id));
    }

    @Transactional(readOnly = true)
    public List<ZktecoDevice> activeDevices() {
        return deviceRepository.findByIsActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<ZktecoDevice> allDevices() {
        return deviceRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long enabledDeviceCount() {
        return deviceRepository.countByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public long employeesWithCredentials() {
        return employeeRepository.countByIsActiveTrueAndBiometricIdIsNotNullAndCardNumberIsNotNull();
    }

    @Transactional(readOnly = true)
    public long todayRecords(String deviceCode) {
        return attendanceRepository.countByDeviceIdAndAttendanceDate(deviceCode, LocalDate.now());
    }

    // ------------------------------------------------------------------ attendance

    /**
     * Saves punches as attendance days (one row per employee and date): earliest check-in and latest
     * check-out win, totals and status are recalculated, and the device's sync times are updated.
     * Device users are matched to employees by biometric ID, then employee number, then employee id
     * (only employees without a biometric ID, as PHP matched number or id).
     */
    @Transactional
    public ImportCounts importPunches(Long deviceId, List<ZkAttendanceLog> punches, LocalDate from, LocalDate to) {
        ZktecoDevice device = device(deviceId);
        Map<String, Employee> employees = matchEmployees(punches.stream().map(ZkAttendanceLog::userId).collect(Collectors.toSet()));

        List<String> errors = new ArrayList<>();
        int skipped = 0;
        Map<Long, Map<LocalDate, List<ZkAttendanceLog>>> byEmployeeDay = new LinkedHashMap<>();
        Map<Long, Employee> employeeById = new HashMap<>();
        Set<String> reportedUnmatched = new LinkedHashSet<>();
        for (ZkAttendanceLog punch : punches) {
            Employee employee = employees.get(punch.userId());
            if (employee == null) {
                skipped++;
                if (reportedUnmatched.add(punch.userId()) && errors.size() < MAX_REPORTED_ERRORS) {
                    errors.add("Device user " + punch.userId() + " matches no employee");
                }
                continue;
            }
            employeeById.put(employee.getId(), employee);
            byEmployeeDay.computeIfAbsent(employee.getId(), k -> new HashMap<>())
                    .computeIfAbsent(punch.timestamp().toLocalDate(), k -> new ArrayList<>())
                    .add(punch);
        }

        Map<String, Attendance> existing = new HashMap<>();
        if (!byEmployeeDay.isEmpty()) {
            for (Attendance a : attendanceRepository.findByEmployeeIdInAndAttendanceDateBetween(byEmployeeDay.keySet(), from, to)) {
                existing.put(key(a.getEmployee().getId(), a.getAttendanceDate()), a);
            }
        }

        int created = 0;
        int updated = 0;
        List<Attendance> toSave = new ArrayList<>();
        for (Map.Entry<Long, Map<LocalDate, List<ZkAttendanceLog>>> perEmployee : byEmployeeDay.entrySet()) {
            Employee employee = employeeById.get(perEmployee.getKey());
            for (Map.Entry<LocalDate, List<ZkAttendanceLog>> day : perEmployee.getValue().entrySet()) {
                LocalTime[] inOut = checkInOut(day.getValue());
                Attendance row = existing.get(key(employee.getId(), day.getKey()));
                if (row == null) {
                    row = new Attendance();
                    row.setEmployee(employee);
                    row.setEmployeeNumber(employee.getEmployeeNumber());
                    row.setAttendanceDate(day.getKey());
                    row.setDeviceId(device.getDeviceId());
                    row.setDeviceSerial(device.getSerialNumber());
                    row.setIsManualEntry(false);
                    row.setCheckInTime(inOut[0]);
                    row.setCheckOutTime(inOut[1]);
                    recalculate(row);
                    toSave.add(row);
                    created++;
                } else {
                    LocalTime in = earliest(row.getCheckInTime(), inOut[0]);
                    LocalTime out = latest(row.getCheckOutTime(), inOut[1]);
                    if (!Objects.equals(in, row.getCheckInTime()) || !Objects.equals(out, row.getCheckOutTime())) {
                        row.setCheckInTime(in);
                        row.setCheckOutTime(out);
                        if (row.getDeviceId() == null) {
                            row.setDeviceId(device.getDeviceId());
                            row.setDeviceSerial(device.getSerialNumber());
                        }
                        recalculate(row);
                        toSave.add(row);
                        updated++;
                    }
                }
            }
        }
        attendanceRepository.saveAll(toSave);

        LocalDateTime now = LocalDateTime.now();
        device.setLastSyncAt(now);
        device.setLastSync(now);
        deviceRepository.save(device);
        return new ImportCounts(created, updated, skipped, errors);
    }

    /** [check-in, check-out] of one day's punches. Undefined states: first punch in, later punches out. */
    private static LocalTime[] checkInOut(List<ZkAttendanceLog> punches) {
        List<ZkAttendanceLog> sorted = new ArrayList<>(punches);
        sorted.sort(Comparator.comparing(ZkAttendanceLog::timestamp));
        LocalTime in = null;
        LocalTime out = null;
        for (int i = 0; i < sorted.size(); i++) {
            ZkAttendanceLog punch = sorted.get(i);
            LocalTime time = punch.timestamp().toLocalTime().withNano(0);
            boolean isIn = IN_PUNCHES.contains(punch.punch()) || (!OUT_PUNCHES.contains(punch.punch()) && i == 0);
            if (isIn) {
                in = earliest(in, time);
            } else {
                out = latest(out, time);
            }
        }
        return new LocalTime[]{in, out};
    }

    private static void recalculate(Attendance row) {
        AttendanceCalculator.applyTotals(row);
        if (row.getCheckInTime() != null) {
            row.setStatus(AttendanceCalculator.determineStatus(row.getCheckInTime(), row.getCheckOutTime()));
        }
    }

    private Map<String, Employee> matchEmployees(Set<String> userIds) {
        Map<String, Employee> matched = new HashMap<>();
        Map<Integer, String> numeric = new HashMap<>();
        for (String userId : userIds) {
            Integer n = parseInt(userId);
            if (n != null) {
                numeric.put(n, userId);
            }
        }
        if (!numeric.isEmpty()) {
            for (Employee e : employeeRepository.findByBiometricIdIn(numeric.keySet())) {
                matched.put(numeric.get(e.getBiometricId()), e);
            }
        }
        Set<String> remaining = new HashSet<>(userIds);
        remaining.removeAll(matched.keySet());
        if (!remaining.isEmpty()) {
            for (Employee e : employeeRepository.findByEmployeeNumberIn(remaining)) {
                matched.put(e.getEmployeeNumber(), e);
            }
            remaining.removeAll(matched.keySet());
        }
        Map<Long, String> byId = new HashMap<>();
        for (String userId : remaining) {
            Integer n = parseInt(userId);
            if (n != null) {
                byId.put(n.longValue(), userId);
            }
        }
        if (!byId.isEmpty()) {
            for (Employee e : employeeRepository.findByIdIn(byId.keySet())) {
                if (e.getBiometricId() == null) {
                    matched.put(byId.get(e.getId()), e);
                }
            }
        }
        return matched;
    }

    // ------------------------------------------------------------------ users

    /** Generates missing credentials (biometric ID, card number, password) and returns what to write. */
    @Transactional
    public BiometricCredentialsDto generateCredentials(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
        Set<Integer> used = new HashSet<>(employeeRepository.findAllBiometricIds());
        if (credentialGenerator.fillMissing(employee, used)) {
            employeeRepository.save(employee);
        }
        return BiometricCredentialsDto.builder()
                .employeeId(employee.getId())
                .employeeName(EmployeeMapper.fullName(employee))
                .biometricId(employee.getBiometricId())
                .cardNumber(employee.getCardNumber())
                .devicePassword(employee.getDevicePassword())
                .build();
    }

    /** One active employee, with credentials generated when missing. */
    @Transactional
    public UserCandidate prepareUser(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
        if (!Boolean.TRUE.equals(employee.getIsActive())) {
            throw new BadRequestException(EmployeeMapper.fullName(employee) + " is not active");
        }
        return prepare(List.of(employee)).get(0);
    }

    /** Every active employee ready for the device (PHP bulkSyncUsersToDevice), with credentials generated when missing. */
    @Transactional
    public List<UserCandidate> prepareAllUsers() {
        return prepare(employeeRepository.findReadyForBiometricSync());
    }

    private List<UserCandidate> prepare(List<Employee> employees) {
        Set<Integer> used = new HashSet<>(employeeRepository.findAllBiometricIds());
        List<Employee> changed = new ArrayList<>();
        List<UserCandidate> candidates = new ArrayList<>(employees.size());
        for (Employee e : employees) {
            if (credentialGenerator.fillMissing(e, used)) {
                changed.add(e);
            }
            candidates.add(new UserCandidate(e.getId(), EmployeeMapper.fullName(e), e.getBiometricId(),
                    e.getCardNumber(), e.getDevicePassword()));
        }
        employeeRepository.saveAll(changed);
        return candidates;
    }

    /** Marks employees as written to the device and updates the device's last sync time. */
    @Transactional
    public void markUsersSynced(Long deviceId, Collection<Long> employeeIds) {
        LocalDateTime now = LocalDateTime.now();
        if (!employeeIds.isEmpty()) {
            List<Employee> employees = employeeRepository.findByIdIn(employeeIds);
            employees.forEach(e -> e.setLastDeviceSync(now));
            employeeRepository.saveAll(employees);
        }
        ZktecoDevice device = device(deviceId);
        device.setLastSyncAt(now);
        deviceRepository.save(device);
    }

    /**
     * Copies card number and password from device users to the employees with the same biometric ID
     * (PHP syncUsersFromDevice). Users without a matching employee are returned, not created.
     */
    @Transactional
    public UserMatch applyDeviceUsers(Long deviceId, List<ZkUser> users) {
        Map<Integer, ZkUser> numeric = new LinkedHashMap<>();
        List<DeviceUserDto> unmatched = new ArrayList<>();
        for (ZkUser u : users) {
            Integer n = parseInt(u.userId());
            if (n == null) {
                unmatched.add(toDto(u));
            } else {
                numeric.put(n, u);
            }
        }
        Map<Integer, Employee> employees = numeric.isEmpty() ? Map.of()
                : employeeRepository.findByBiometricIdIn(numeric.keySet()).stream()
                .collect(Collectors.toMap(Employee::getBiometricId, Function.identity(), (a, b) -> a));
        LocalDateTime now = LocalDateTime.now();
        List<Employee> updated = new ArrayList<>();
        for (Map.Entry<Integer, ZkUser> entry : numeric.entrySet()) {
            Employee employee = employees.get(entry.getKey());
            ZkUser user = entry.getValue();
            if (employee == null) {
                unmatched.add(toDto(user));
                continue;
            }
            if (user.card() > 0) {
                employee.setCardNumber(BiometricCredentialGenerator.padCard(String.valueOf(user.card())));
            }
            if (user.password() != null && !user.password().isBlank()) {
                employee.setDevicePassword(user.password());
            }
            employee.setLastDeviceSync(now);
            updated.add(employee);
        }
        employeeRepository.saveAll(updated);
        ZktecoDevice device = device(deviceId);
        device.setLastSyncAt(now);
        deviceRepository.save(device);
        return new UserMatch(updated.size(), unmatched);
    }

    @Transactional(readOnly = true)
    public List<Employee> employeesForSync() {
        return employeeRepository.findReadyForBiometricSync();
    }

    // ------------------------------------------------------------------ helpers

    private static DeviceUserDto toDto(ZkUser u) {
        return DeviceUserDto.builder()
                .uid(u.uid())
                .userId(u.userId())
                .name(u.name())
                .cardNumber(u.card() > 0 ? u.card() : null)
                .privilege(u.privilege())
                .build();
    }

    private static String key(Long employeeId, LocalDate date) {
        return employeeId + "|" + date;
    }

    private static LocalTime earliest(LocalTime a, LocalTime b) {
        if (a == null) {
            return b;
        }
        return b == null || !b.isBefore(a) ? a : b;
    }

    private static LocalTime latest(LocalTime a, LocalTime b) {
        if (a == null) {
            return b;
        }
        return b == null || !b.isAfter(a) ? a : b;
    }

    private static Integer parseInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
