package com.famari.accounting.serviceimpl.currency;

import com.famari.accounting.dto.currency.ExchangeRateLineRequestDto;
import com.famari.accounting.dto.currency.ExchangeRateRequestDto;
import com.famari.accounting.dto.currency.ExchangeRateResponseDto;
import com.famari.accounting.entity.currency.Currency;
import com.famari.accounting.entity.currency.ExchangeRate;
import com.famari.accounting.mapper.currency.CurrencyMapper;
import com.famari.accounting.repository.currency.CurrencyRepository;
import com.famari.accounting.repository.currency.ExchangeRateRepository;
import com.famari.accounting.service.currency.ExchangeRateService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private final ExchangeRateRepository rateRepository;
    private final CurrencyRepository currencyRepository;
    private final CurrencyMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<ExchangeRateResponseDto> search(Long currencyId, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<ExchangeRate> spec = Specification
                .where(SpecificationUtil.<ExchangeRate>equal("currency.id", currencyId))
                .and(SpecificationUtil.dateBetween("rateDate", from, to));
        return rateRepository.findAll(spec, pageable).map(mapper::toRateDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExchangeRateResponseDto> latest() {
        return rateRepository.findLatestPerCurrency().stream().map(mapper::toRateDto).toList();
    }

    @Override
    @Transactional
    public List<ExchangeRateResponseDto> save(ExchangeRateRequestDto request) {
        Set<Long> seen = new HashSet<>();
        List<ExchangeRateResponseDto> saved = new ArrayList<>();
        for (ExchangeRateLineRequestDto line : request.getRates()) {
            if (!seen.add(line.getCurrencyId())) {
                throw new BadRequestException("Each currency can appear only once per date.");
            }
            Currency currency = currencyRepository.findById(line.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", line.getCurrencyId()));
            if (Boolean.TRUE.equals(currency.getIsBaseCurrency())) {
                throw new BadRequestException(currency.getCurrencyCode() + " is the base currency; its rate is always 1.");
            }
            ExchangeRate rate = rateRepository.findByCurrencyIdAndRateDate(currency.getId(), request.getRateDate())
                    .orElseGet(ExchangeRate::new);
            BigDecimal average = line.getRate();
            rate.setCurrency(currency);
            rate.setRateDate(request.getRateDate());
            rate.setAverageRate(average);
            rate.setBuyRate(line.getBuyRate() != null ? line.getBuyRate() : average);
            rate.setSellRate(line.getSellRate() != null ? line.getSellRate() : average);
            rate.setIsActive(true);
            rateRepository.save(rate);
            saved.add(mapper.toRateDto(rate));
        }
        auditTrail.log("exchange_rates.updated", "ExchangeRate", null,
                Map.of("rate_date", request.getRateDate().toString(), "count", saved.size()));
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ExchangeRate rate = rateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Exchange rate", id));
        rateRepository.delete(rate);
        auditTrail.log("exchange_rate.deleted", "ExchangeRate", id, Map.of("rate_date", rate.getRateDate().toString()));
    }
}
