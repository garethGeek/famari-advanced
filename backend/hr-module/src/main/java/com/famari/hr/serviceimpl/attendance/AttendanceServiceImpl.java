package com.famari.hr.serviceimpl.attendance;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.DateUtil;
import com.famari.hr.util.HrPaging;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.attendance.AttendanceExportRowDto;
import com.famari.hr.dto.attendance.AttendanceRequestDto;
import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.attendance.AttendanceStatsDto;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.enums.attendance.AttendanceStatus;
import com.famari.hr.mapper.attendance.AttendanceMapper;
import com.famari.hr.mapper.employee.EmployeeMapper;
import com.famari.hr.repository.attendance.AttendanceRepository;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.hr.service.attendance.AttendanceService;
import com.famari.hr.serviceimpl.zkteco.DeviceNameResolver;
import com.famari.hr.util.AttendanceCalculator;
import com.famari.uaa.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    /** date desc, check-in asc (PHP ordering). */
    private static final Sort LIST_SORT = Sort.by(Sort.Order.desc("attendanceDate"), Sort.Order.asc("checkInTime"));
    private static final DateTimeFormatter HH_MM_SS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final AttendanceMapper attendanceMapper;
    private final DeviceNameResolver deviceNames;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceResponseDto> search(LocalDate startDate, LocalDate endDate, Long employeeId, String department,
                                              String deviceId, int page, int size) {
        Pageable pageable = HrPaging.sorted(page, size, LIST_SORT);
        Page<Attendance> rows = attendanceRepository.findAll(filter(startDate, endDate, employeeId, department, deviceId), pageable);
        Map<String, String> names = deviceNames.namesFor(rows.getContent());
        return rows.map(a -> attendanceMapper.toDto(a, names));
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceStatsDto todayStats() {
        LocalDate today = LocalDate.now();
        long totalEmployees = employeeRepository.countByIsActive(true);
        long present = attendanceRepository.countByAttendanceDateAndStatusNot(today, AttendanceStatus.ABSENT);
        return AttendanceStatsDto.builder()
                .totalEmployees(totalEmployees)
                .present(present)
                .absent(Math.max(0, totalEmployees - present))
                .late(attendanceRepository.countByAttendanceDateAndStatus(today, AttendanceStatus.LATE))
                .total(attendanceRepository.countByAttendanceDate(today))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceExportRowDto> export(LocalDate startDate, LocalDate endDate, Long employeeId, String department,
                                               String deviceId) {
        List<Attendance> rows = attendanceRepository.findAll(filter(startDate, endDate, employeeId, department, deviceId), LIST_SORT);
        Map<String, String> names = deviceNames.namesFor(rows);
        return rows.stream().map(a -> toExportRow(a, names)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponseDto getById(Long id) {
        Attendance attendance = find(id);
        return attendanceMapper.toDetailDto(attendance, deviceNames.namesFor(List.of(attendance)));
    }

    @Override
    @Transactional
    public AttendanceResponseDto create(AttendanceRequestDto request) {
        validateTimes(request);
        Employee employee = findEmployee(request.getEmployeeId());
        if (attendanceRepository.existsByEmployeeIdAndAttendanceDate(employee.getId(), request.getAttendanceDate())) {
            throw new DuplicateResourceException("Attendance record already exists for this employee on the selected date.");
        }
        Attendance attendance = new Attendance();
        apply(attendance, employee, request);
        attendance.setIsManualEntry(true);
        Long userId = loggedUser.getId();
        if (userId != null) {
            attendance.setCreatedByUser(userRepository.getReferenceById(userId));
        }
        attendanceRepository.save(attendance);

        auditTrail.log("attendance.created", "Attendance", attendance.getId(), auditDetails(attendance));
        return attendanceMapper.toDto(attendance, Map.of());
    }

    @Override
    @Transactional
    public AttendanceResponseDto update(Long id, AttendanceRequestDto request) {
        validateTimes(request);
        Attendance attendance = find(id);
        Employee employee = findEmployee(request.getEmployeeId());
        if (attendanceRepository.existsByEmployeeIdAndAttendanceDateAndIdNot(employee.getId(), request.getAttendanceDate(), id)) {
            throw new DuplicateResourceException("Another attendance record already exists for this employee on the selected date.");
        }
        Map<String, Object> before = auditDetails(attendance);
        apply(attendance, employee, request);
        attendanceRepository.save(attendance);

        auditTrail.logChange("attendance.updated", "Attendance", attendance.getId(), before, auditDetails(attendance));
        return attendanceMapper.toDetailDto(attendance, deviceNames.namesFor(List.of(attendance)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Attendance attendance = find(id);
        Map<String, Object> details = auditDetails(attendance);
        attendanceRepository.delete(attendance);
        auditTrail.log("attendance.deleted", "Attendance", id, details);
    }

    // ------------------------------------------------------------------ helpers

    private Specification<Attendance> filter(LocalDate startDate, LocalDate endDate, Long employeeId, String department,
                                             String deviceId) {
        LocalDate today = LocalDate.now();
        LocalDate from = startDate != null ? startDate : DateUtil.startOfMonth(today);
        LocalDate to = endDate != null ? endDate : today;
        return Specification.where(SpecificationUtil.<Attendance>dateBetween("attendanceDate", from, to))
                .and(SpecificationUtil.equal("employee.id", employeeId))
                .and(SpecificationUtil.equal("employee.department", StringUtil.trimToNull(department)))
                .and(SpecificationUtil.equal("deviceId", StringUtil.trimToNull(deviceId)));
    }

    private void apply(Attendance a, Employee employee, AttendanceRequestDto r) {
        a.setEmployee(employee);
        a.setEmployeeNumber(employee.getEmployeeNumber());
        a.setAttendanceDate(r.getAttendanceDate());
        a.setCheckInTime(r.getCheckInTime().withNano(0));
        a.setCheckOutTime(r.getCheckOutTime() == null ? null : r.getCheckOutTime().withNano(0));
        a.setStatus(r.getStatus());
        a.setNotes(StringUtil.trimToNull(r.getNotes()));
        AttendanceCalculator.applyTotals(a);
    }

    private static void validateTimes(AttendanceRequestDto r) {
        if (r.getCheckOutTime() != null && r.getCheckInTime() != null && !r.getCheckOutTime().isAfter(r.getCheckInTime())) {
            throw new BadRequestException("Check-out time must be after check-in time");
        }
    }

    private AttendanceExportRowDto toExportRow(Attendance a, Map<String, String> names) {
        Employee e = a.getEmployee();
        String hoursWorked = "";
        if (a.getCheckInTime() != null && a.getCheckOutTime() != null) {
            int minutes = AttendanceCalculator.workedMinutes(a.getCheckInTime(), a.getCheckOutTime());
            hoursWorked = (minutes / 60) + ":" + String.format("%02d", minutes % 60);
        }
        return AttendanceExportRowDto.builder()
                .employeeNumber(e == null ? "" : e.getEmployeeNumber())
                .employeeName(e == null ? "" : EmployeeMapper.fullName(e))
                .department(e == null || e.getDepartment() == null ? "" : e.getDepartment())
                .date(a.getAttendanceDate().toString())
                .checkIn(time(a.getCheckInTime()))
                .checkOut(time(a.getCheckOutTime()))
                .hoursWorked(hoursWorked)
                .status(a.getStatus() == null ? "" : StringUtil.humanize(a.getStatus().name()))
                .source(Boolean.TRUE.equals(a.getIsManualEntry()) ? "Manual" : "Device")
                .device(a.getDeviceId() == null ? "" : names.getOrDefault(a.getDeviceId(), ""))
                .notes(a.getNotes() == null ? "" : a.getNotes())
                .build();
    }

    private static String time(LocalTime t) {
        return t == null ? "" : t.format(HH_MM_SS);
    }

    private Attendance find(Long id) {
        return attendanceRepository.findWithEmployeeById(id).orElseThrow(() -> new ResourceNotFoundException("Attendance", id));
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new BadRequestException("The selected employee does not exist"));
    }

    private static Map<String, Object> auditDetails(Attendance a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("employee_id", a.getEmployee() == null ? null : a.getEmployee().getId());
        m.put("attendance_date", a.getAttendanceDate());
        m.put("check_in_time", a.getCheckInTime());
        m.put("check_out_time", a.getCheckOutTime());
        m.put("status", a.getStatus());
        m.put("is_manual_entry", a.getIsManualEntry());
        return m;
    }
}
