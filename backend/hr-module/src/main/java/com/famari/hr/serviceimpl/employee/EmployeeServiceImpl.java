package com.famari.hr.serviceimpl.employee;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.employee.EmployeeAttendanceSummaryDto;
import com.famari.hr.dto.employee.EmployeeRequestDto;
import com.famari.hr.dto.employee.EmployeeResponseDto;
import com.famari.hr.dto.employee.EmployeeStatsDto;
import com.famari.hr.dto.employee.NextEmployeeNumberDto;
import com.famari.hr.entity.attendance.Attendance;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.enums.attendance.AttendanceStatus;
import com.famari.hr.mapper.employee.EmployeeMapper;
import com.famari.hr.repository.attendance.AttendanceRepository;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.hr.repository.payroll.PayrollEntryRepository;
import com.famari.hr.repository.payroll.PayslipRepository;
import com.famari.hr.service.employee.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final String NUMBER_FORMAT = "EMP-YYYY-NNNN";

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final PayrollEntryRepository payrollEntryRepository;
    private final PayslipRepository payslipRepository;
    private final EmployeeMapper employeeMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDto> search(String search, String department, String status, Pageable pageable) {
        Specification<Employee> spec = Specification.where(SpecificationUtil.<Employee>search(search,
                        "firstName", "lastName", "employeeNumber", "email", "department", "position"))
                .and(SpecificationUtil.equal("department", StringUtil.trimToNull(department)))
                .and(SpecificationUtil.isTrue("isActive", activeFilter(status)));
        return employeeRepository.findAll(spec, pageable).map(employeeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeStatsDto stats() {
        List<EmployeeStatsDto.DepartmentCountDto> departments = employeeRepository.countGroupedByDepartment().stream()
                .map(row -> new EmployeeStatsDto.DepartmentCountDto((String) row[0], ((Number) row[1]).longValue()))
                .toList();
        return EmployeeStatsDto.builder()
                .totalEmployees(employeeRepository.count())
                .activeEmployees(employeeRepository.countByIsActive(true))
                .inactiveEmployees(employeeRepository.countByIsActive(false))
                .departmentStats(departments)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(String department, Boolean activeOnly) {
        Specification<Employee> spec = Specification.where(SpecificationUtil.<Employee>equal("department", StringUtil.trimToNull(department)))
                .and(SpecificationUtil.isTrue("isActive", activeOnly == null || activeOnly ? Boolean.TRUE : null));
        return employeeRepository.findAll(spec, Sort.by("firstName", "lastName")).stream()
                .map(employeeMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> departments() {
        return employeeRepository.findDistinctDepartments();
    }

    @Override
    @Transactional(readOnly = true)
    public NextEmployeeNumberDto nextEmployeeNumber() {
        return new NextEmployeeNumberDto(generateEmployeeNumber(), NUMBER_FORMAT, LocalDate.now().format(DateUtil.YYYY));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDto getById(Long id) {
        return employeeMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public EmployeeResponseDto create(EmployeeRequestDto request) {
        String email = normalizeEmail(request.getEmail());
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        Employee employee = new Employee();
        employee.setEmployeeNumber(generateEmployeeNumber());
        apply(employee, request, email);
        employeeRepository.save(employee);

        auditTrail.log("employee.created", "Employee", employee.getId(),
                Map.of("employee_number", employee.getEmployeeNumber(), "name", EmployeeMapper.fullName(employee)));
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeResponseDto update(Long id, EmployeeRequestDto request) {
        Employee employee = find(id);
        String number = StringUtil.trimToNull(request.getEmployeeNumber());
        if (number == null) {
            throw new BadRequestException("Employee number is required");
        }
        if (employeeRepository.existsByEmployeeNumberAndIdNot(number, id)) {
            throw new DuplicateResourceException("The employee number has already been taken");
        }
        String email = normalizeEmail(request.getEmail());
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        Map<String, Object> before = snapshot(employee);
        employee.setEmployeeNumber(number);
        apply(employee, request, email);
        employeeRepository.save(employee);

        auditTrail.logChange("employee.updated", "Employee", employee.getId(), before, snapshot(employee));
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Employee employee = find(id);
        if (payrollEntryRepository.existsByEmployeeId(id) || payslipRepository.existsByEmployeeId(id)) {
            throw new DataInUseException("The employee has payroll records and cannot be deleted. Deactivate the employee instead.");
        }
        // attendances.employee_id was ON DELETE CASCADE in MySQL
        int attendanceRows = attendanceRepository.deleteByEmployeeId(id);
        employeeRepository.delete(employee);
        employeeRepository.flush();
        auditTrail.log("employee.deleted", "Employee", id, Map.of("employee_number", employee.getEmployeeNumber(),
                "name", EmployeeMapper.fullName(employee), "attendance_records_deleted", attendanceRows));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeAttendanceSummaryDto attendanceSummary(Long id, LocalDate startDate, LocalDate endDate) {
        find(id);
        LocalDate today = LocalDate.now();
        LocalDate from = startDate != null ? startDate : DateUtil.startOfMonth(today);
        LocalDate to = endDate != null ? endDate : today;
        if (to.isBefore(from)) {
            throw new BadRequestException("End date must be on or after the start date");
        }
        List<Attendance> rows = attendanceRepository.findByEmployeeIdAndAttendanceDateBetween(id, from, to);
        return EmployeeAttendanceSummaryDto.builder()
                .employeeId(id)
                .startDate(from)
                .endDate(to)
                .totalDays(rows.size())
                .presentDays(rows.stream().filter(a -> a.getStatus() != AttendanceStatus.ABSENT).count())
                .absentDays(rows.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count())
                .lateDays(rows.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count())
                .overtimeDays(rows.stream().filter(a -> a.getStatus() == AttendanceStatus.OVERTIME).count())
                .totalMinutes(rows.stream().mapToLong(a -> a.getTotalHours() == null ? 0 : a.getTotalHours()).sum())
                .overtimeMinutes(rows.stream().mapToLong(a -> a.getOvertimeHours() == null ? 0 : a.getOvertimeHours()).sum())
                .build();
    }

    // ------------------------------------------------------------------ helpers

    /** EMP-YYYY-NNNN: last number of the current year + 1 (PHP Employee::generateEmployeeNumber). */
    private String generateEmployeeNumber() {
        String prefix = "EMP-" + LocalDate.now().format(DateUtil.YYYY) + "-";
        String last = employeeRepository.findTopByEmployeeNumberStartingWithOrderByEmployeeNumberDesc(prefix)
                .map(Employee::getEmployeeNumber)
                .orElse(null);
        String next = ReferenceNumberUtil.next(prefix, last, 4);
        while (employeeRepository.existsByEmployeeNumber(next)) {
            next = ReferenceNumberUtil.next(prefix, next, 4);
        }
        return next;
    }

    private void apply(Employee e, EmployeeRequestDto r, String email) {
        e.setFirstName(r.getFirstName().trim());
        e.setLastName(r.getLastName().trim());
        e.setEmail(email);
        e.setPhone(StringUtil.trimToNull(r.getPhone()));
        e.setDepartment(r.getDepartment().trim());
        e.setPosition(r.getPosition().trim());
        e.setHireDate(r.getHireDate());
        e.setBasicSalary(MoneyUtil.round(r.getBasicSalary()));
        e.setHourlyRate(r.getHourlyRate() == null ? null : MoneyUtil.round(r.getHourlyRate()));
        e.setBankAccountNumber(StringUtil.trimToNull(r.getBankAccountNumber()));
        e.setTaxId(StringUtil.trimToNull(r.getTaxId()));
        e.setIsActive(r.getIsActive() == null || r.getIsActive());
    }

    private Employee find(Long id) {
        return employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** "active" -> true, "inactive" -> false, anything else -> no filter. */
    private static Boolean activeFilter(String status) {
        if ("active".equalsIgnoreCase(status)) {
            return Boolean.TRUE;
        }
        if ("inactive".equalsIgnoreCase(status)) {
            return Boolean.FALSE;
        }
        return null;
    }

    private static Map<String, Object> snapshot(Employee e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("employee_number", e.getEmployeeNumber());
        m.put("first_name", e.getFirstName());
        m.put("last_name", e.getLastName());
        m.put("email", e.getEmail());
        m.put("phone", e.getPhone());
        m.put("department", e.getDepartment());
        m.put("position", e.getPosition());
        m.put("hire_date", e.getHireDate());
        m.put("basic_salary", e.getBasicSalary());
        m.put("hourly_rate", e.getHourlyRate());
        m.put("is_active", e.getIsActive());
        return m;
    }
}
