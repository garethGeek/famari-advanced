package com.famari.accounting.service.account;

import com.famari.accounting.dto.account.ChartOfAccountRequestDto;
import com.famari.accounting.dto.account.ChartOfAccountResponseDto;
import com.famari.accounting.dto.account.ChartOfAccountSummaryDto;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.common.dto.LookupDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ChartOfAccountService {

    Page<ChartOfAccountResponseDto> search(String search, ChartOfAccountAccountType accountType,
                                           ChartOfAccountAccountSubtype accountSubtype, Boolean isActive,
                                           Long parentAccountId, Pageable pageable);

    /**
     * Accounts for dropdowns, ordered by code.
     *
     * @param activeOnly  only active accounts (default)
     * @param topLevelOnly only accounts without a parent (PHP createAccount parent list)
     */
    List<LookupDto> lookup(ChartOfAccountAccountType accountType, ChartOfAccountAccountSubtype accountSubtype,
                           boolean activeOnly, boolean topLevelOnly);

    ChartOfAccountSummaryDto summary();

    ChartOfAccountResponseDto getById(Long id);

    ChartOfAccountResponseDto create(ChartOfAccountRequestDto request);

    ChartOfAccountResponseDto update(Long id, ChartOfAccountRequestDto request);

    void delete(Long id);
}
