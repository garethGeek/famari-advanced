package com.famari.accounting.service.bank;

import com.famari.accounting.dto.bank.BankAccountRequestDto;
import com.famari.accounting.dto.bank.BankAccountResponseDto;
import com.famari.accounting.dto.bank.BankCashOverviewDto;
import com.famari.accounting.enums.bank.BankAccountAccountType;
import com.famari.common.dto.LookupDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/** Bank and cash accounts (PHP AccountingController@bankCashManagement, @bankAccounts; BankAccount model). */
public interface BankAccountService {

    Page<BankAccountResponseDto> search(String search, BankAccountAccountType accountType, Boolean isActive, String currency,
                                        Pageable pageable);

    /** Accounts for dropdowns (name = bank - account (number), code = currency). */
    List<LookupDto> lookup(boolean activeOnly);

    /** Bank & cash index: active accounts, recent transactions with running balance, month inflows/outflows. */
    BankCashOverviewDto overview(Long bankAccountId);

    BankAccountResponseDto getById(Long id);

    BankAccountResponseDto create(BankAccountRequestDto request);

    BankAccountResponseDto update(Long id, BankAccountRequestDto request);

    /** PHP BankAccount::setAsDefault: the only default account of its currency. */
    BankAccountResponseDto setDefault(Long id);

    void delete(Long id);
}
