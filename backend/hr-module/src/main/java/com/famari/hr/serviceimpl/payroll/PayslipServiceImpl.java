package com.famari.hr.serviceimpl.payroll;

import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.hr.dto.payroll.PayslipResponseDto;
import com.famari.hr.entity.payroll.Payslip;
import com.famari.hr.mapper.payroll.PayrollMapper;
import com.famari.hr.repository.payroll.PayslipRepository;
import com.famari.hr.service.payroll.PayslipService;
import com.famari.hr.util.HrPaging;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PayslipServiceImpl implements PayslipService {

    private static final Sort LIST_SORT = Sort.by(Sort.Order.desc("generatedDate"), Sort.Order.desc("id"));

    private final PayslipRepository payslipRepository;
    private final PayrollMapper payrollMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<PayslipResponseDto> search(String search, Long employeeId, String payrollNumber, int page, int size) {
        Specification<Payslip> spec = Specification.where(SpecificationUtil.<Payslip>search(search,
                        "payslipNumber", "employee.firstName", "employee.lastName", "employee.employeeNumber"))
                .and(SpecificationUtil.equal("employee.id", employeeId))
                .and(SpecificationUtil.equal("payrollEntry.payrollNumber", StringUtil.trimToNull(payrollNumber)));
        return payslipRepository.findAll(spec, HrPaging.sorted(page, size, LIST_SORT)).map(payrollMapper::toPayslipDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PayslipResponseDto getById(Long id) {
        return payslipRepository.findWithDetailsById(id)
                .map(payrollMapper::toPayslipDto)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip", id));
    }
}
