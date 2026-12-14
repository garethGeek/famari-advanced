package com.famari.accounting.serviceimpl.tax;

import com.famari.accounting.dto.tax.TaxCalculationDto;
import com.famari.accounting.dto.tax.TaxConfigurationRequestDto;
import com.famari.accounting.dto.tax.TaxConfigurationResponseDto;
import com.famari.accounting.dto.tax.TaxTransactionResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.tax.TaxConfiguration;
import com.famari.accounting.entity.tax.TaxTransaction;
import com.famari.accounting.enums.tax.TaxConfigurationTaxType;
import com.famari.accounting.enums.tax.TaxTransactionTransactionType;
import com.famari.accounting.mapper.tax.TaxMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.tax.TaxConfigurationRepository;
import com.famari.accounting.repository.tax.TaxTransactionRepository;
import com.famari.accounting.service.tax.TaxConfigurationService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaxConfigurationServiceImpl implements TaxConfigurationService {

    private final TaxConfigurationRepository taxRepository;
    private final TaxTransactionRepository transactionRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final TaxMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<TaxConfigurationResponseDto> search(String search, TaxConfigurationTaxType taxType, Boolean isActive, Pageable pageable) {
        Specification<TaxConfiguration> spec = Specification
                .where(SpecificationUtil.<TaxConfiguration>search(search, "taxName", "taxCode", "description"))
                .and(SpecificationUtil.equal("taxType", taxType))
                .and(SpecificationUtil.equal("isActive", isActive));
        LocalDate today = DateUtil.today();
        return taxRepository.findAll(spec, pageable).map(t -> mapper.toDto(t, today));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup() {
        return taxRepository.findEffective(DateUtil.today()).stream().map(mapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaxConfigurationResponseDto getById(Long id) {
        return mapper.toDto(find(id), DateUtil.today());
    }

    @Override
    @Transactional
    public TaxConfigurationResponseDto create(TaxConfigurationRequestDto request) {
        String code = request.getTaxCode().trim().toUpperCase();
        if (taxRepository.existsByTaxCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Tax code " + code + " is already used.");
        }
        TaxConfiguration tax = new TaxConfiguration();
        apply(tax, request);
        taxRepository.save(tax);
        auditTrail.log("tax_configuration.created", "TaxConfiguration", tax.getId(),
                Map.of("tax_code", tax.getTaxCode(), "rate", tax.getTaxRate()));
        return mapper.toDto(tax, DateUtil.today());
    }

    @Override
    @Transactional
    public TaxConfigurationResponseDto update(Long id, TaxConfigurationRequestDto request) {
        TaxConfiguration tax = find(id);
        String code = request.getTaxCode().trim().toUpperCase();
        if (taxRepository.existsByTaxCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("Tax code " + code + " is already used.");
        }
        apply(tax, request);
        taxRepository.save(tax);
        auditTrail.log("tax_configuration.updated", "TaxConfiguration", id, Map.of("tax_code", tax.getTaxCode(), "rate", tax.getTaxRate()));
        return mapper.toDto(tax, DateUtil.today());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TaxConfiguration tax = find(id);
        if (transactionRepository.existsByTaxConfigurationId(id)) {
            throw new DataInUseException("Tax " + tax.getTaxCode() + " has transactions; deactivate it instead.");
        }
        taxRepository.delete(tax);
        taxRepository.flush();
        auditTrail.log("tax_configuration.deleted", "TaxConfiguration", id, Map.of("tax_code", tax.getTaxCode()));
    }

    @Override
    @Transactional(readOnly = true)
    public TaxCalculationDto calculate(Long id, BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new BadRequestException("The amount must be zero or more.");
        }
        TaxConfiguration tax = find(id);
        BigDecimal base = MoneyUtil.round(amount);
        BigDecimal taxAmount = MoneyUtil.percentOf(base, tax.getTaxRate());
        return TaxCalculationDto.builder()
                .taxConfigurationId(tax.getId())
                .taxCode(tax.getTaxCode())
                .taxRate(tax.getTaxRate())
                .baseAmount(base)
                .taxAmount(taxAmount)
                .totalAmount(MoneyUtil.add(base, taxAmount))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaxTransactionResponseDto> transactions(Long taxConfigurationId, TaxTransactionTransactionType type,
                                                        LocalDate from, LocalDate to, Pageable pageable) {
        Specification<TaxTransaction> spec = Specification
                .where(SpecificationUtil.<TaxTransaction>equal("taxConfiguration.id", taxConfigurationId))
                .and(SpecificationUtil.equal("transactionType", type))
                .and(SpecificationUtil.dateBetween("transactionDate", from, to));
        return transactionRepository.findAll(spec, pageable).map(mapper::toTransactionDto);
    }

    private TaxConfiguration find(Long id) {
        return taxRepository.findDetailedById(id).orElseThrow(() -> new ResourceNotFoundException("Tax configuration", id));
    }

    private void apply(TaxConfiguration tax, TaxConfigurationRequestDto request) {
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getEffectiveDate())) {
            throw new BadRequestException("The end date cannot be before the effective date.");
        }
        ChartOfAccount account = chartOfAccountRepository.findById(request.getChartOfAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getChartOfAccountId()));
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new BadRequestException("Account " + account.getAccountCode() + " is inactive.");
        }
        tax.setTaxName(request.getTaxName().trim());
        tax.setTaxCode(request.getTaxCode().trim().toUpperCase());
        tax.setTaxType(request.getTaxType());
        tax.setTaxRate(request.getTaxRate());
        tax.setDescription(StringUtil.trimToNull(request.getDescription()));
        tax.setChartOfAccount(account);
        tax.setIsActive(request.getIsActive() == null || request.getIsActive());
        tax.setEffectiveDate(request.getEffectiveDate());
        tax.setEndDate(request.getEndDate());
    }
}
