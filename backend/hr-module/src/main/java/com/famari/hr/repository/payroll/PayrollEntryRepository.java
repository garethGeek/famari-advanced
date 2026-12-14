package com.famari.hr.repository.payroll;

import com.famari.hr.dto.payroll.PayrollRunSummaryDto;
import com.famari.hr.entity.payroll.PayrollEntry;
import com.famari.hr.enums.payroll.PayrollStatus;
import com.famari.hr.enums.payroll.PayrollType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollEntryRepository extends JpaRepository<PayrollEntry, Long>, JpaSpecificationExecutor<PayrollEntry> {

    /** One row per payroll run (entries grouped by payroll_number). Pass an unsorted Pageable. */
    @Query(value = """
            select new com.famari.hr.dto.payroll.PayrollRunSummaryDto(
                p.payrollNumber, p.payrollType, p.payPeriodStart, p.payPeriodEnd, p.payDate, p.status,
                count(p), sum(p.grossPay), sum(p.totalDeductions), sum(p.netPay), max(p.processedAt), min(p.createdAt))
            from PayrollEntry p
            where p.status in :statuses and p.payPeriodStart between :from and :to
            group by p.payrollNumber, p.payrollType, p.payPeriodStart, p.payPeriodEnd, p.payDate, p.status
            order by min(p.createdAt) desc
            """,
            countQuery = """
            select count(distinct p.payrollNumber) from PayrollEntry p
            where p.status in :statuses and p.payPeriodStart between :from and :to
            """)
    Page<PayrollRunSummaryDto> findRunSummaries(@Param("statuses") Collection<PayrollStatus> statuses,
                                                @Param("from") LocalDate from, @Param("to") LocalDate to,
                                                Pageable pageable);

    @Query("""
            select new com.famari.hr.dto.payroll.PayrollRunSummaryDto(
                p.payrollNumber, p.payrollType, p.payPeriodStart, p.payPeriodEnd, p.payDate, p.status,
                count(p), sum(p.grossPay), sum(p.totalDeductions), sum(p.netPay), max(p.processedAt), min(p.createdAt))
            from PayrollEntry p
            where p.payrollNumber = :payrollNumber
            group by p.payrollNumber, p.payrollType, p.payPeriodStart, p.payPeriodEnd, p.payDate, p.status
            """)
    Optional<PayrollRunSummaryDto> findRunSummary(@Param("payrollNumber") String payrollNumber);

    @Query("""
            select p from PayrollEntry p join fetch p.employee e
            where p.payrollNumber = :payrollNumber
            order by e.firstName, e.lastName
            """)
    List<PayrollEntry> findRunEntries(@Param("payrollNumber") String payrollNumber);

    Optional<PayrollEntry> findTopByPayrollNumberStartingWithOrderByPayrollNumberDesc(String prefix);

    /** Entries of other non-cancelled runs of the same type whose period overlaps [start, end]. */
    @Query("""
            select p from PayrollEntry p join fetch p.employee e
            where e.id in :employeeIds and p.payrollType = :type and p.status <> :excluded
              and p.payPeriodStart <= :end and p.payPeriodEnd >= :start
            """)
    List<PayrollEntry> findOverlapping(@Param("employeeIds") Collection<Long> employeeIds,
                                       @Param("type") PayrollType type,
                                       @Param("excluded") PayrollStatus excluded,
                                       @Param("start") LocalDate start, @Param("end") LocalDate end);

    boolean existsByEmployeeId(Long employeeId);

    @Query("select coalesce(sum(p.netPay), 0) from PayrollEntry p where p.status = :status")
    BigDecimal sumNetPayByStatus(@Param("status") PayrollStatus status);

    @Query("select count(distinct p.payrollNumber) from PayrollEntry p where p.status = :status")
    long countRunsByStatus(@Param("status") PayrollStatus status);

    @Query("select count(distinct p.payrollNumber) from PayrollEntry p where p.payPeriodStart between :from and :to")
    long countRunsWithPeriodStartBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Modifying
    @Query("delete from PayrollEntry p where p.payrollNumber = :payrollNumber")
    int deleteByPayrollNumber(@Param("payrollNumber") String payrollNumber);
}
