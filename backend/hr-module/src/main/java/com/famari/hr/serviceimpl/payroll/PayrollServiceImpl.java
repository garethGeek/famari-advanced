package com.famari.hr.serviceimpl.payroll;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.payroll.PayrollEntryResponseDto;
import com.famari.hr.dto.payroll.PayrollLineRequestDto;
import com.famari.hr.dto.payroll.PayrollPreviewDto;
import com.famari.hr.dto.payroll.PayrollRequestDto;
import com.famari.hr.dto.payroll.PayrollRunDetailDto;
import com.famari.hr.dto.payroll.PayrollRunSummaryDto;
import com.famari.hr.dto.payroll.PayrollStatsDto;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.entity.payroll.PayrollEntry;
import com.famari.hr.entity.payroll.Payslip;
import com.famari.hr.enums.payroll.PayrollStatus;
import com.famari.hr.enums.payroll.PayrollType;
import com.famari.hr.mapper.employee.EmployeeMapper;
import com.famari.hr.mapper.payroll.PayrollMapper;
import com.famari.hr.repository.attendance.AttendanceRepository;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.hr.repository.payroll.PayrollEntryRepository;
import com.famari.hr.repository.payroll.PayslipRepository;
import com.famari.hr.service.payroll.PayrollService;
import com.famari.hr.util.HrPaging;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private static final LocalDate MIN_DATE = LocalDate.of(1900, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(9999, 12, 31);
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    private final PayrollEntryRepository payrollEntryRepository;
    private final PayslipRepository payslipRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final PayrollMapper payrollMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<PayrollRunSummaryDto> search(Integer month, Integer year, PayrollStatus status, int page, int size) {
        if (month != null && (month < 1 || month > 12)) {
            throw new BadRequestException("Month must be between 1 and 12");
        }
        LocalDate from = MIN_DATE;
        LocalDate to = MAX_DATE;
        if (year != null || month != null) {
            int y = year != null ? year : LocalDate.now().getYear();
            if (y < 1900 || y > 9999) {
                throw new BadRequestException("Year must be between 1900 and 9999");
            }
            from = month != null ? LocalDate.of(y, month, 1) : LocalDate.of(y, 1, 1);
            to = month != null ? DateUtil.endOfMonth(from) : LocalDate.of(y, 12, 31);
        }
        Set<PayrollStatus> statuses = status != null ? EnumSet.of(status) : EnumSet.allOf(PayrollStatus.class);
        return payrollEntryRepository.findRunSummaries(statuses, from, to, HrPaging.unsorted(page, size));
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollStatsDto stats() {
        LocalDate today = LocalDate.now();
        return PayrollStatsDto.builder()
                .totalPayroll(MoneyUtil.round(payrollEntryRepository.sumNetPayByStatus(PayrollStatus.PROCESSED)))
                .processedRuns(payrollEntryRepository.countRunsByStatus(PayrollStatus.PROCESSED))
                .pendingRuns(payrollEntryRepository.countRunsByStatus(PayrollStatus.PENDING))
                .thisMonthRuns(payrollEntryRepository.countRunsWithPeriodStartBetween(
                        DateUtil.startOfMonth(today), DateUtil.endOfMonth(today)))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollRunDetailDto get(String payrollNumber) {
        return detail(payrollNumber, runEntries(payrollNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public PayrollPreviewDto preview(PayrollRequestDto request) {
        List<PayrollEntry> entries = calculate(request);
        List<PayrollEntryResponseDto> lines = entries.stream().map(e -> payrollMapper.toEntryDto(e, null)).toList();
        return PayrollPreviewDto.builder()
                .employeeCount(lines.size())
                .totalGross(total(entries, PayrollEntry::getGrossPay))
                .totalDeductions(total(entries, PayrollEntry::getTotalDeductions))
                .totalNet(total(entries, PayrollEntry::getNetPay))
                .entries(lines)
                .build();
    }

    @Override
    @Transactional
    public PayrollRunDetailDto create(PayrollRequestDto request) {
        List<PayrollEntry> entries = calculate(request);
        String number = nextPayrollNumber();
        String notes = StringUtil.trimToNull(request.getNotes());
        for (PayrollEntry entry : entries) {
            entry.setPayrollNumber(number);
            entry.setNotes(notes);
            entry.setStatus(PayrollStatus.PENDING);
        }
        payrollEntryRepository.saveAll(entries);
        payrollEntryRepository.flush();

        auditTrail.log("payroll.created", runAudit(number, request.getPayrollType(), request.getPayPeriodStart(),
                request.getPayPeriodEnd(), entries));
        return detail(number, runEntries(number));
    }

    @Override
    @Transactional
    public PayrollRunDetailDto process(String payrollNumber) {
        List<PayrollEntry> entries = runEntries(payrollNumber);
        requireStatus(entries, PayrollStatus.PENDING, "Only pending payroll runs can be processed");

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        String prefix = "PS-" + today.format(DateUtil.YYYYMM) + "-";
        String last = payslipRepository.findTopByPayslipNumberStartingWithOrderByPayslipNumberDesc(prefix)
                .map(Payslip::getPayslipNumber)
                .orElse(null);
        long sequence = ReferenceNumberUtil.nextSequence(prefix, last);

        List<Payslip> payslips = new ArrayList<>(entries.size());
        for (PayrollEntry entry : entries) {
            entry.setStatus(PayrollStatus.PROCESSED);
            entry.setProcessedAt(now);
            Payslip payslip = new Payslip();
            payslip.setEmployee(entry.getEmployee());
            payslip.setPayrollEntry(entry);
            payslip.setPayslipNumber(ReferenceNumberUtil.build(prefix, sequence++, 5));
            payslip.setGeneratedDate(today);
            payslip.setIsSent(false);
            payslips.add(payslip);
        }
        payrollEntryRepository.saveAll(entries);
        payslipRepository.saveAll(payslips);
        payslipRepository.flush();

        PayrollEntry first = entries.get(0);
        Map<String, Object> details = runAudit(payrollNumber, first.getPayrollType(), first.getPayPeriodStart(),
                first.getPayPeriodEnd(), entries);
        details.put("payslips_generated", payslips.size());
        auditTrail.log("payroll.processed", details);
        return detail(payrollNumber, entries);
    }

    @Override
    @Transactional
    public PayrollRunDetailDto cancel(String payrollNumber) {
        List<PayrollEntry> entries = runEntries(payrollNumber);
        requireStatus(entries, PayrollStatus.PENDING, "Only pending payroll runs can be cancelled");
        entries.forEach(e -> e.setStatus(PayrollStatus.CANCELLED));
        payrollEntryRepository.saveAll(entries);
        payrollEntryRepository.flush();

        PayrollEntry first = entries.get(0);
        auditTrail.log("payroll.cancelled", runAudit(payrollNumber, first.getPayrollType(), first.getPayPeriodStart(),
                first.getPayPeriodEnd(), entries));
        return detail(payrollNumber, entries);
    }

    @Override
    @Transactional
    public void delete(String payrollNumber) {
        List<PayrollEntry> entries = runEntries(payrollNumber);
        PayrollStatus status = entries.get(0).getStatus();
        if (status == PayrollStatus.PROCESSED) {
            throw new InvalidStateException("A processed payroll run has payslips and cannot be deleted");
        }
        PayrollEntry first = entries.get(0);
        Map<String, Object> details = runAudit(payrollNumber, first.getPayrollType(), first.getPayPeriodStart(),
                first.getPayPeriodEnd(), entries);
        details.put("status", status);
        payrollEntryRepository.deleteByPayrollNumber(payrollNumber);
        auditTrail.log("payroll.deleted", details);
    }

    // ------------------------------------------------------------------ calculation

    /** Builds the (unsaved) entries of a run from the request. */
    private List<PayrollEntry> calculate(PayrollRequestDto request) {
        LocalDate start = request.getPayPeriodStart();
        LocalDate end = request.getPayPeriodEnd();
        if (end.isBefore(start)) {
            throw new BadRequestException("Pay period end must be on or after the pay period start");
        }
        if (request.getPayDate().isBefore(start)) {
            throw new BadRequestException("Pay date must be on or after the pay period start");
        }

        Map<Long, PayrollLineRequestDto> lines = new LinkedHashMap<>();
        for (PayrollLineRequestDto line : request.getEmployees()) {
            if (lines.put(line.getEmployeeId(), line) != null) {
                throw new BadRequestException("An employee is listed more than once");
            }
        }

        List<Employee> employees = selectEmployees(request, lines);
        if (employees.isEmpty()) {
            throw new BadRequestException("No employees selected for this payroll");
        }
        List<Long> ids = employees.stream().map(Employee::getId).toList();
        checkOverlap(ids, request.getPayrollType(), start, end);

        PayrollType type = request.getPayrollType();
        Map<Long, BigDecimal> overtime = (type == PayrollType.REGULAR || type == PayrollType.OVERTIME)
                ? attendanceOvertimeHours(ids, start, end)
                : Map.of();

        List<PayrollEntry> entries = new ArrayList<>(employees.size());
        for (Employee employee : employees) {
            PayrollLineRequestDto line = lines.get(employee.getId());
            entries.add(buildEntry(employee, line, request, overtime.getOrDefault(employee.getId(), BigDecimal.ZERO)));
        }
        return entries;
    }

    private List<Employee> selectEmployees(PayrollRequestDto request, Map<Long, PayrollLineRequestDto> lines) {
        String department = StringUtil.trimToNull(request.getDepartment());
        if (request.isIncludeAllEmployees()) {
            List<Employee> employees = department == null
                    ? employeeRepository.findByIsActiveTrueOrderByFirstNameAscLastNameAsc()
                    : employeeRepository.findByIsActiveTrueAndDepartmentOrderByFirstNameAscLastNameAsc(department);
            Set<Long> included = employees.stream().map(Employee::getId).collect(Collectors.toSet());
            for (Long id : lines.keySet()) {
                if (!included.contains(id)) {
                    throw new BadRequestException("Employee " + id + " is not an active employee"
                            + (department == null ? "" : " of the " + department + " department"));
                }
            }
            return employees;
        }

        if (lines.isEmpty()) {
            throw new BadRequestException("Select at least one employee");
        }
        Map<Long, Employee> found = employeeRepository.findByIdIn(lines.keySet()).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        List<Employee> employees = new ArrayList<>(lines.size());
        for (Long id : lines.keySet()) {
            Employee employee = found.get(id);
            if (employee == null) {
                throw new ResourceNotFoundException("Employee", id);
            }
            if (!Boolean.TRUE.equals(employee.getIsActive())) {
                throw new BadRequestException(EmployeeMapper.fullName(employee) + " is not active");
            }
            if (department != null && !department.equals(employee.getDepartment())) {
                throw new BadRequestException(EmployeeMapper.fullName(employee) + " is not in the " + department + " department");
            }
            employees.add(employee);
        }
        employees.sort((a, b) -> EmployeeMapper.fullName(a).compareToIgnoreCase(EmployeeMapper.fullName(b)));
        return employees;
    }

    /** Rejects a second non-cancelled run of the same type for the same employee and overlapping period. */
    private void checkOverlap(List<Long> employeeIds, PayrollType type, LocalDate start, LocalDate end) {
        List<PayrollEntry> overlapping = payrollEntryRepository.findOverlapping(employeeIds, type, PayrollStatus.CANCELLED, start, end);
        if (overlapping.isEmpty()) {
            return;
        }
        String sample = overlapping.stream()
                .limit(5)
                .map(p -> EmployeeMapper.fullName(p.getEmployee()) + " (" + p.getPayrollNumber() + ")")
                .collect(Collectors.joining(", "));
        throw new DuplicateResourceException("A " + type.name().toLowerCase() + " payroll already covers this period for: "
                + sample + (overlapping.size() > 5 ? " and " + (overlapping.size() - 5) + " more" : ""));
    }

    /** Overtime recorded in attendance (minutes) converted to hours, per employee. */
    private Map<Long, BigDecimal> attendanceOvertimeHours(List<Long> employeeIds, LocalDate start, LocalDate end) {
        Map<Long, BigDecimal> hours = new HashMap<>();
        for (Object[] row : attendanceRepository.sumOvertimeMinutes(employeeIds, start, end)) {
            long minutes = ((Number) row[1]).longValue();
            hours.put(((Number) row[0]).longValue(),
                    BigDecimal.valueOf(minutes).divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP));
        }
        return hours;
    }

    private PayrollEntry buildEntry(Employee employee, PayrollLineRequestDto line, PayrollRequestDto request,
                                    BigDecimal attendanceOvertime) {
        PayrollType type = request.getPayrollType();
        BigDecimal basicPay = line != null && line.getBasicPay() != null
                ? line.getBasicPay()
                : (type == PayrollType.REGULAR ? employee.getBasicSalary() : BigDecimal.ZERO);
        BigDecimal overtimeHours = line != null && line.getOvertimeHours() != null ? line.getOvertimeHours() : attendanceOvertime;

        PayrollEntry e = new PayrollEntry();
        e.setEmployee(employee);
        e.setPayrollType(type);
        e.setPayPeriodStart(request.getPayPeriodStart());
        e.setPayPeriodEnd(request.getPayPeriodEnd());
        e.setPayDate(request.getPayDate());
        e.setBasicPay(MoneyUtil.round(basicPay));
        e.setOvertimeHours(MoneyUtil.round(overtimeHours));
        e.setOvertimePay(MoneyUtil.multiply(overtimeHours, MoneyUtil.zeroIfNull(employee.getHourlyRate())));
        e.setAllowances(MoneyUtil.round(line == null ? null : line.getAllowances()));
        e.setBonus(MoneyUtil.round(line == null ? null : line.getBonus()));
        e.setCommission(MoneyUtil.round(line == null ? null : line.getCommission()));
        e.setTaxDeduction(MoneyUtil.round(line == null ? null : line.getTaxDeduction()));
        e.setNssfDeduction(MoneyUtil.round(line == null ? null : line.getNssfDeduction()));
        e.setNhifDeduction(MoneyUtil.round(line == null ? null : line.getNhifDeduction()));
        e.setOtherDeductions(MoneyUtil.round(line == null ? null : line.getOtherDeductions()));

        BigDecimal gross = MoneyUtil.add(MoneyUtil.add(MoneyUtil.add(e.getBasicPay(), e.getOvertimePay()),
                MoneyUtil.add(e.getAllowances(), e.getBonus())), e.getCommission());
        BigDecimal deductions = MoneyUtil.add(MoneyUtil.add(e.getTaxDeduction(), e.getNssfDeduction()),
                MoneyUtil.add(e.getNhifDeduction(), e.getOtherDeductions()));
        BigDecimal net = MoneyUtil.subtract(gross, deductions);

        String name = EmployeeMapper.fullName(employee);
        if (gross.signum() == 0) {
            throw new BadRequestException("Gross pay for " + name + " is zero: enter the amounts to pay or remove the employee");
        }
        if (net.signum() < 0) {
            throw new BadRequestException("Deductions for " + name + " are higher than the gross pay");
        }
        e.setGrossPay(gross);
        e.setTotalDeductions(deductions);
        e.setNetPay(net);
        e.setStatus(PayrollStatus.PENDING);
        return e;
    }

    // ------------------------------------------------------------------ helpers

    /** PAY-yyyyMM-NNNN, next number of the current month. */
    private String nextPayrollNumber() {
        String prefix = "PAY-" + LocalDate.now().format(DateUtil.YYYYMM) + "-";
        String last = payrollEntryRepository.findTopByPayrollNumberStartingWithOrderByPayrollNumberDesc(prefix)
                .map(PayrollEntry::getPayrollNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, 4);
    }

    private List<PayrollEntry> runEntries(String payrollNumber) {
        List<PayrollEntry> entries = payrollEntryRepository.findRunEntries(payrollNumber);
        if (entries.isEmpty()) {
            throw new ResourceNotFoundException("Payroll run " + payrollNumber + " not found");
        }
        return entries;
    }

    private static void requireStatus(List<PayrollEntry> entries, PayrollStatus required, String message) {
        if (entries.get(0).getStatus() != required) {
            throw new InvalidStateException(message + " (this run is " + entries.get(0).getStatus().name().toLowerCase() + ")");
        }
    }

    private PayrollRunDetailDto detail(String payrollNumber, List<PayrollEntry> entries) {
        PayrollRunSummaryDto summary = payrollEntryRepository.findRunSummary(payrollNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll run " + payrollNumber + " not found"));
        Set<Long> entryIds = new HashSet<>();
        entries.forEach(e -> entryIds.add(e.getId()));
        Map<Long, Payslip> payslips = payslipRepository.findByPayrollEntryIdIn(entryIds).stream()
                .collect(Collectors.toMap(s -> s.getPayrollEntry().getId(), Function.identity(), (a, b) -> a));
        PayrollEntry first = entries.get(0);
        return PayrollRunDetailDto.builder()
                .summary(summary)
                .notes(first.getNotes())
                .createdBy(first.getCreatedBy())
                .entries(entries.stream().map(e -> payrollMapper.toEntryDto(e, payslips.get(e.getId()))).toList())
                .build();
    }

    private static BigDecimal total(List<PayrollEntry> entries, Function<PayrollEntry, BigDecimal> field) {
        BigDecimal sum = BigDecimal.ZERO;
        for (PayrollEntry entry : entries) {
            sum = MoneyUtil.add(sum, field.apply(entry));
        }
        return MoneyUtil.round(sum);
    }

    private static Map<String, Object> runAudit(String number, PayrollType type, LocalDate start, LocalDate end,
                                                List<PayrollEntry> entries) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("payroll_number", number);
        details.put("payroll_type", type);
        details.put("pay_period_start", start);
        details.put("pay_period_end", end);
        details.put("employees", entries.size());
        details.put("total_net", total(entries, PayrollEntry::getNetPay));
        return details;
    }
}
