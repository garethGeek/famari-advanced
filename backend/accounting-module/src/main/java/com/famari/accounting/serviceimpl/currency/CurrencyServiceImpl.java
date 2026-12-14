package com.famari.accounting.serviceimpl.currency;

import com.famari.accounting.dto.currency.CurrencyRequestDto;
import com.famari.accounting.dto.currency.CurrencyResponseDto;
import com.famari.accounting.entity.currency.Currency;
import com.famari.accounting.entity.currency.ExchangeRate;
import com.famari.accounting.mapper.currency.CurrencyMapper;
import com.famari.accounting.repository.currency.CurrencyRepository;
import com.famari.accounting.repository.currency.ExchangeRateRepository;
import com.famari.accounting.service.currency.CurrencyService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final ExchangeRateRepository rateRepository;
    private final CurrencyMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public List<CurrencyResponseDto> list(Boolean isActive) {
        Map<Long, ExchangeRate> latest = latestRates();
        return currencyRepository.findAllByOrderByCurrencyCodeAsc().stream()
                .filter(c -> isActive == null || isActive.equals(c.getIsActive()))
                .map(c -> mapper.toDto(c, latest.get(c.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup() {
        return currencyRepository.findByIsActiveTrueOrderByCurrencyCodeAsc().stream().map(mapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CurrencyResponseDto getById(Long id) {
        return mapper.toDto(find(id), latestRates().get(id));
    }

    @Override
    @Transactional
    public CurrencyResponseDto create(CurrencyRequestDto request) {
        String code = request.getCurrencyCode().trim().toUpperCase();
        if (currencyRepository.existsByCurrencyCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Currency " + code + " already exists.");
        }
        Currency currency = new Currency();
        apply(currency, request);
        currencyRepository.save(currency);
        if (Boolean.TRUE.equals(currency.getIsBaseCurrency())) {
            currencyRepository.clearBaseExcept(currency.getId());
        }
        auditTrail.log("currency.created", "Currency", currency.getId(), Map.of("currency_code", code));
        return mapper.toDto(currency, null);
    }

    @Override
    @Transactional
    public CurrencyResponseDto update(Long id, CurrencyRequestDto request) {
        Currency currency = find(id);
        String code = request.getCurrencyCode().trim().toUpperCase();
        if (currencyRepository.existsByCurrencyCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("Currency " + code + " already exists.");
        }
        boolean wasBase = Boolean.TRUE.equals(currency.getIsBaseCurrency());
        if (wasBase && !Boolean.TRUE.equals(request.getIsBaseCurrency())) {
            throw new InvalidStateException("Make another currency the base currency first.");
        }
        apply(currency, request);
        currencyRepository.save(currency);
        if (Boolean.TRUE.equals(currency.getIsBaseCurrency())) {
            currencyRepository.clearBaseExcept(id);
        }
        auditTrail.log("currency.updated", "Currency", id, Map.of("currency_code", code));
        return mapper.toDto(currency, latestRates().get(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Currency currency = find(id);
        if (Boolean.TRUE.equals(currency.getIsBaseCurrency())) {
            throw new InvalidStateException("The base currency cannot be deleted.");
        }
        if (rateRepository.existsByCurrencyId(id)) {
            throw new DataInUseException("Currency " + currency.getCurrencyCode() + " has exchange rates; deactivate it instead.");
        }
        currencyRepository.delete(currency);
        currencyRepository.flush();
        auditTrail.log("currency.deleted", "Currency", id, Map.of("currency_code", currency.getCurrencyCode()));
    }

    private Currency find(Long id) {
        return currencyRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Currency", id));
    }

    private Map<Long, ExchangeRate> latestRates() {
        Map<Long, ExchangeRate> map = new HashMap<>();
        rateRepository.findLatestPerCurrency().forEach(r -> map.putIfAbsent(r.getCurrency().getId(), r));
        return map;
    }

    private void apply(Currency currency, CurrencyRequestDto request) {
        boolean base = Boolean.TRUE.equals(request.getIsBaseCurrency());
        boolean active = request.getIsActive() == null || request.getIsActive();
        if (base && !active) {
            throw new BadRequestException("The base currency must be active.");
        }
        currency.setCurrencyCode(request.getCurrencyCode().trim().toUpperCase());
        currency.setCurrencyName(request.getCurrencyName().trim());
        currency.setSymbol(request.getSymbol().trim());
        currency.setIsBaseCurrency(base);
        currency.setIsActive(active);
    }
}
