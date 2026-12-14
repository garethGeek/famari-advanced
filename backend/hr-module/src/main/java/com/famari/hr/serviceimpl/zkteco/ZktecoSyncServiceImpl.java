package com.famari.hr.serviceimpl.zkteco;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ExternalServiceException;
import com.famari.hr.config.ZktecoProperties;
import com.famari.hr.dto.zkteco.AttendanceSyncRequestDto;
import com.famari.hr.dto.zkteco.AttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.BiometricCredentialsDto;
import com.famari.hr.dto.zkteco.BulkAttendanceSyncResultDto;
import com.famari.hr.dto.zkteco.DeviceLogClearResultDto;
import com.famari.hr.dto.zkteco.SyncEmployeeDto;
import com.famari.hr.dto.zkteco.SyncEmployeesDto;
import com.famari.hr.dto.zkteco.UserImportResultDto;
import com.famari.hr.dto.zkteco.UserSyncResultDto;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import com.famari.hr.mapper.employee.EmployeeMapper;
import com.famari.hr.service.zkteco.ZkAttendanceLog;
import com.famari.hr.service.zkteco.ZkConnectionException;
import com.famari.hr.service.zkteco.ZkUser;
import com.famari.hr.service.zkteco.ZktecoClient;
import com.famari.hr.service.zkteco.ZktecoSession;
import com.famari.hr.service.zkteco.ZktecoSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Device operations. Methods run without a surrounding transaction (NOT_SUPPORTED) so that no
 * database connection is held while a device answers; every database step is a short
 * transaction in {@link ZktecoSyncStore}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class ZktecoSyncServiceImpl implements ZktecoSyncService {

    private static final int MAX_REPORTED_ERRORS = 10;
    private static final int MAX_UID = 65535;
    private static final long MAX_CARD = 0xFFFFFFFFL;

    private final ZktecoClient client;
    private final ZktecoSyncStore store;
    private final ZktecoProperties properties;
    private final AuditTrail auditTrail;

    // ------------------------------------------------------------------ attendance

    @Override
    public AttendanceSyncResultDto syncAttendance(Long deviceId, AttendanceSyncRequestDto request) {
        ZktecoDevice device = store.device(deviceId);
        LocalDate today = LocalDate.now();
        LocalDate end = request != null && request.getEndDate() != null ? request.getEndDate() : today;
        LocalDate start = request != null && request.getStartDate() != null
                ? request.getStartDate()
                : end.minusDays(Math.max(0, properties.getSyncDefaultDays()));
        if (end.isBefore(start)) {
            throw new BadRequestException("End date must be on or after the start date");
        }
        AttendanceSyncResultDto result = pull(device, start, end);
        auditTrail.log("zkteco_device.attendance_synced", "ZktecoDevice", device.getId(), Map.of(
                "start_date", start, "end_date", end, "total_records", result.getTotalRecords(),
                "new_records", result.getNewRecords(), "updated_records", result.getUpdatedRecords(),
                "skipped_records", result.getSkippedRecords()));
        return result;
    }

    @Override
    public BulkAttendanceSyncResultDto syncAll() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(0, properties.getSyncDefaultDays()));
        List<AttendanceSyncResultDto> results = new ArrayList<>();
        int ok = 0;
        int failed = 0;
        int total = 0;
        int created = 0;
        int updated = 0;
        // One device after the other: two devices can hold punches of the same employee and day
        for (ZktecoDevice device : store.activeDevices()) {
            try {
                AttendanceSyncResultDto r = pull(device, start, end);
                results.add(r);
                ok++;
                total += r.getTotalRecords();
                created += r.getNewRecords();
                updated += r.getUpdatedRecords();
            } catch (ExternalServiceException ex) {
                log.warn("ZKTeco sync of {} failed: {}", device.getName(), ex.getMessage());
                failed++;
                results.add(AttendanceSyncResultDto.builder()
                        .deviceId(device.getId())
                        .deviceName(device.getName())
                        .success(false)
                        .startDate(start)
                        .endDate(end)
                        .errors(List.of(ex.getMessage()))
                        .message("Sync failed: " + ex.getMessage())
                        .build());
            }
        }
        String message = results.isEmpty()
                ? "No active devices to sync"
                : "Synced " + ok + " device(s): " + created + " new and " + updated + " updated attendance records"
                + (failed > 0 ? "; " + failed + " device(s) failed" : "");
        auditTrail.log("zkteco_device.attendance_synced_all", Map.of("devices_synced", ok, "devices_failed", failed,
                "total_records", total, "new_records", created, "updated_records", updated));
        return BulkAttendanceSyncResultDto.builder()
                .devicesSynced(ok)
                .devicesFailed(failed)
                .totalRecords(total)
                .newRecords(created)
                .updatedRecords(updated)
                .results(results)
                .message(message)
                .build();
    }

    private AttendanceSyncResultDto pull(ZktecoDevice device, LocalDate start, LocalDate end) {
        List<ZkAttendanceLog> punches;
        try (ZktecoSession session = client.open(device.getIpAddress(), device.getPort())) {
            session.disableDevice();
            try {
                punches = session.getAttendance();
            } finally {
                enableQuietly(session, device);
            }
        }
        List<ZkAttendanceLog> inRange = punches.stream()
                .filter(p -> p.userId() != null && !p.userId().isBlank())
                .filter(p -> {
                    LocalDate d = p.timestamp().toLocalDate();
                    return !d.isBefore(start) && !d.isAfter(end);
                })
                .toList();
        ZktecoSyncStore.ImportCounts counts = store.importPunches(device.getId(), inRange, start, end);
        String message = "Synced " + inRange.size() + " punches from " + device.getName() + ": "
                + counts.newRecords() + " new, " + counts.updatedRecords() + " updated"
                + (counts.skippedRecords() > 0 ? ", " + counts.skippedRecords() + " from unknown users skipped" : "");
        return AttendanceSyncResultDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .success(true)
                .startDate(start)
                .endDate(end)
                .totalRecords(inRange.size())
                .newRecords(counts.newRecords())
                .updatedRecords(counts.updatedRecords())
                .skippedRecords(counts.skippedRecords())
                .errors(counts.errors())
                .message(message)
                .build();
    }

    @Override
    public DeviceLogClearResultDto clearDeviceLog(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        int records;
        try (ZktecoSession session = client.open(device.getIpAddress(), device.getPort())) {
            session.disableDevice();
            try {
                records = session.readSizes().records();
                session.clearAttendance();
                session.refreshData();
            } finally {
                enableQuietly(session, device);
            }
        }
        auditTrail.log("zkteco_device.log_cleared", "ZktecoDevice", device.getId(),
                Map.of("name", device.getName(), "records_cleared", records));
        return DeviceLogClearResultDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .clearedRecords(records)
                .message(records + " attendance records were cleared from " + device.getName()
                        + ". Attendance already imported into the system was kept.")
                .build();
    }

    // ------------------------------------------------------------------ users

    @Override
    public UserSyncResultDto addEmployee(Long deviceId, Long employeeId) {
        ZktecoDevice device = store.device(deviceId);
        ZktecoSyncStore.UserCandidate candidate = store.prepareUser(employeeId);
        UserSyncResultDto result = push(device, List.of(candidate));
        auditTrail.log("zkteco_device.employee_added", "ZktecoDevice", device.getId(),
                Map.of("employee_id", employeeId, "biometric_id", candidate.biometricId(), "success", result.isSuccess()));
        if (!result.isSuccess()) {
            throw new ExternalServiceException("Failed to add " + candidate.name() + " to " + device.getName() + ": "
                    + String.join("; ", result.getErrors()));
        }
        return result;
    }

    @Override
    public UserSyncResultDto syncUsers(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        List<ZktecoSyncStore.UserCandidate> candidates = store.prepareAllUsers();
        if (candidates.isEmpty()) {
            throw new BadRequestException("There are no active employees to sync");
        }
        UserSyncResultDto result = push(device, candidates);
        auditTrail.log("zkteco_device.users_synced", "ZktecoDevice", device.getId(), Map.of(
                "total_users", result.getTotalUsers(), "synced", result.getSyncedCount(), "failed", result.getFailedCount()));
        return result;
    }

    /**
     * Writes users to the device: reuses the slot of a user with the same enrolment number, otherwise
     * uses the biometric ID as slot when free, otherwise the next free slot.
     */
    private UserSyncResultDto push(ZktecoDevice device, List<ZktecoSyncStore.UserCandidate> candidates) {
        List<String> errors = new ArrayList<>();
        List<Long> synced = new ArrayList<>();
        int failed = 0;
        boolean interrupted = false;
        try (ZktecoSession session = client.open(device.getIpAddress(), device.getPort())) {
            session.disableDevice();
            try {
                Map<String, Integer> slotByUserId = new HashMap<>();
                Set<Integer> usedSlots = new HashSet<>();
                for (ZkUser u : session.getUsers()) {
                    slotByUserId.put(u.userId(), u.uid());
                    usedSlots.add(u.uid());
                }
                int index = 0;
                for (ZktecoSyncStore.UserCandidate c : candidates) {
                    index++;
                    String userId = String.valueOf(c.biometricId());
                    Integer slot = slotByUserId.get(userId);
                    if (slot == null) {
                        slot = freeSlot(c.biometricId(), usedSlots);
                        if (slot == null) {
                            failed++;
                            addError(errors, c.name() + ": the device has no free user slot");
                            continue;
                        }
                    }
                    long card = card(c.cardNumber());
                    if (card == 0 && c.cardNumber() != null && !c.cardNumber().isBlank()) {
                        addError(errors, c.name() + ": card number " + c.cardNumber() + " cannot be stored on the device, saved without card");
                    }
                    try {
                        session.setUser(new ZkUser(slot, userId, c.name(), c.password(), 0, "", card));
                        slotByUserId.put(userId, slot);
                        usedSlots.add(slot);
                        synced.add(c.employeeId());
                    } catch (ZkConnectionException ex) {
                        int notTried = candidates.size() - index + 1;
                        failed += notTried;
                        addError(errors, "Connection lost while writing " + c.name() + " (" + notTried
                                + " user(s) not written): " + ex.getMessage());
                        break;
                    } catch (ExternalServiceException ex) {
                        failed++;
                        addError(errors, c.name() + ": " + ex.getMessage());
                    }
                }
                if (!synced.isEmpty()) {
                    session.refreshData();
                }
            } finally {
                enableQuietly(session, device);
            }
        } catch (ExternalServiceException ex) {
            if (synced.isEmpty()) {
                throw ex;
            }
            // Users were written before the failure: record them and report the failure
            interrupted = true;
            addError(errors, ex.getMessage());
        }
        store.markUsersSynced(device.getId(), synced);

        boolean success = failed == 0 && !interrupted;
        String message = success
                ? "Synced " + synced.size() + " user(s) to " + device.getName()
                : "Synced " + synced.size() + " of " + candidates.size() + " user(s) to " + device.getName() + "; " + failed + " failed";
        return UserSyncResultDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .success(success)
                .totalUsers(candidates.size())
                .syncedCount(synced.size())
                .failedCount(failed)
                .errors(errors)
                .message(message)
                .build();
    }

    @Override
    public UserImportResultDto importUsers(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        List<ZkUser> users;
        try (ZktecoSession session = client.open(device.getIpAddress(), device.getPort())) {
            users = session.getUsers();
        }
        ZktecoSyncStore.UserMatch match = store.applyDeviceUsers(device.getId(), users);
        auditTrail.log("zkteco_device.users_imported", "ZktecoDevice", device.getId(), Map.of(
                "device_users", users.size(), "updated", match.updatedUsers(), "unmatched", match.unmatchedUsers().size()));
        String message = "Read " + users.size() + " user(s) from " + device.getName() + ": " + match.updatedUsers()
                + " employee(s) updated"
                + (match.unmatchedUsers().isEmpty() ? "" : ", " + match.unmatchedUsers().size()
                + " user(s) match no employee (give an employee that biometric ID to link it)");
        return UserImportResultDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .totalDeviceUsers(users.size())
                .updatedUsers(match.updatedUsers())
                .unmatchedUsers(match.unmatchedUsers())
                .errors(List.of())
                .message(message)
                .build();
    }

    @Override
    public SyncEmployeesDto employeesForSync(Long deviceId) {
        ZktecoDevice device = store.device(deviceId);
        List<SyncEmployeeDto> employees = store.employeesForSync().stream().map(ZktecoSyncServiceImpl::toSyncDto).toList();
        return SyncEmployeesDto.builder()
                .deviceId(device.getId())
                .deviceName(device.getName())
                .totalEmployees(employees.size())
                .readyForSync((int) employees.stream().filter(SyncEmployeeDto::isReadyForSync).count())
                .withCredentials((int) employees.stream().filter(e -> e.getMissingCredentials().isEmpty()).count())
                .employees(employees)
                .build();
    }

    @Override
    public BiometricCredentialsDto generateCredentials(Long employeeId) {
        BiometricCredentialsDto credentials = store.generateCredentials(employeeId);
        auditTrail.log("employee.biometric_credentials_generated", "Employee", employeeId,
                Map.of("biometric_id", credentials.getBiometricId(), "card_number", credentials.getCardNumber()));
        return credentials;
    }

    // ------------------------------------------------------------------ helpers

    private static SyncEmployeeDto toSyncDto(Employee e) {
        List<String> missing = new ArrayList<>();
        if (e.getBiometricId() == null) {
            missing.add("Biometric ID");
        }
        if (e.getCardNumber() == null || e.getCardNumber().isBlank()) {
            missing.add("Card Number");
        }
        if (e.getDevicePassword() == null || e.getDevicePassword().isBlank()) {
            missing.add("Device Password");
        }
        return SyncEmployeeDto.builder()
                .id(e.getId())
                .employeeNumber(e.getEmployeeNumber())
                .name(EmployeeMapper.fullName(e))
                .department(e.getDepartment())
                .position(e.getPosition())
                .biometricId(e.getBiometricId())
                .cardNumber(e.getCardNumber())
                .hasDevicePassword(e.getDevicePassword() != null && !e.getDevicePassword().isBlank())
                .lastDeviceSync(e.getLastDeviceSync())
                // PHP isReadyForBiometricSync: active, with number and names (credentials are generated on sync)
                .readyForSync(true)
                .missingCredentials(missing)
                .build();
    }

    /** The biometric ID when it is a free slot, otherwise the lowest free slot. */
    private static Integer freeSlot(int biometricId, Set<Integer> usedSlots) {
        if (biometricId >= 1 && biometricId <= MAX_UID && !usedSlots.contains(biometricId)) {
            return biometricId;
        }
        for (int slot = 1; slot <= MAX_UID; slot++) {
            if (!usedSlots.contains(slot)) {
                return slot;
            }
        }
        return null;
    }

    /** Card number as the device stores it (32-bit), 0 when missing or too large. */
    private static long card(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank() || !cardNumber.trim().chars().allMatch(Character::isDigit)) {
            return 0;
        }
        String digits = cardNumber.trim();
        if (digits.length() > 10) {
            return 0;
        }
        long value = Long.parseLong(digits);
        return value > MAX_CARD ? 0 : value;
    }

    private static void addError(List<String> errors, String error) {
        if (errors.size() < MAX_REPORTED_ERRORS) {
            errors.add(error);
        }
    }

    private static void enableQuietly(ZktecoSession session, ZktecoDevice device) {
        try {
            session.enableDevice();
        } catch (ExternalServiceException ex) {
            log.warn("ZKTeco {}: could not re-enable the device: {}", device.getName(), ex.getMessage());
        }
    }
}
