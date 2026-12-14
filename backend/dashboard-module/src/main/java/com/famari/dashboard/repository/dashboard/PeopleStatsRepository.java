package com.famari.dashboard.repository.dashboard;

import com.famari.dashboard.util.DateRange;
import com.famari.hr.enums.attendance.AttendanceStatus;
import com.famari.hr.enums.payroll.PayrollStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Employee, attendance, ZKTeco device and customer aggregates for the dashboard
 * (entities Employee, Attendance, ZktecoDevice, Customer).
 */
@Repository
public class PeopleStatsRepository extends AggregateQuerySupport {

    public long countEmployees() {
        return count("select count(e) from Employee e");
    }

    public long countActiveEmployees() {
        return count("select count(e) from Employee e where e.isActive = true");
    }

    /** Distinct employees with an attendance record on the date whose status is not ABSENT. */
    public long countEmployeesPresentOn(LocalDate date) {
        return count("""
                select count(distinct a.employee.id) from Attendance a
                where a.attendanceDate = :onDate and (a.status is null or a.status <> :absent)
                """, Map.of("onDate", date, "absent", AttendanceStatus.ABSENT));
    }

    public long countZktecoDevices() {
        return count("select count(z) from ZktecoDevice z");
    }

    public long countActiveZktecoDevices() {
        return count("select count(z) from ZktecoDevice z where z.isActive = true");
    }

    public long countCustomers() {
        return count("select count(c) from Customer c");
    }

    /** Customers registered (created) within the period. */
    public long countCustomersCreated(DateRange period) {
        return count("""
                select count(c) from Customer c
                where c.createdAt >= :periodStart and c.createdAt < :periodEnd
                """, Map.of("periodStart", period.startInclusive(), "periodEnd", period.endExclusive()));
    }

    /** Gross pay of payroll runs (not cancelled) whose pay date falls in the period: the payroll cost of the month. */
    public BigDecimal sumPayrollGross(DateRange period) {
        return sum("""
                select coalesce(sum(p.grossPay), 0) from PayrollEntry p
                where p.payDate between :fromDate and :toDate and p.status <> :cancelled
                """, Map.of("fromDate", period.from(), "toDate", period.to(), "cancelled", PayrollStatus.CANCELLED));
    }
}
