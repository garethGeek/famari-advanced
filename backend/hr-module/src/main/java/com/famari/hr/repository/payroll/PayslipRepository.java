package com.famari.hr.repository.payroll;

import com.famari.hr.entity.payroll.Payslip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, Long>, JpaSpecificationExecutor<Payslip> {

    @Override
    @EntityGraph(attributePaths = {"employee", "payrollEntry"})
    Page<Payslip> findAll(Specification<Payslip> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"employee", "payrollEntry"})
    Optional<Payslip> findWithDetailsById(Long id);

    Optional<Payslip> findTopByPayslipNumberStartingWithOrderByPayslipNumberDesc(String prefix);

    List<Payslip> findByPayrollEntryIdIn(Collection<Long> payrollEntryIds);

    boolean existsByEmployeeId(Long employeeId);
}

