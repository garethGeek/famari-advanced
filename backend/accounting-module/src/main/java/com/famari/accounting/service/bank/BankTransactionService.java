package com.famari.accounting.service.bank;

import com.famari.accounting.dto.bank.BankTransactionRequestDto;
import com.famari.accounting.dto.bank.BankTransactionResponseDto;
import com.famari.accounting.enums.bank.BankTransactionTransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/** Bank transactions (PHP AccountingController@bankTransactions, @storeBankTransaction). */
public interface BankTransactionService {

    Page<BankTransactionResponseDto> search(String search, Long bankAccountId, BankTransactionTransactionType type, Boolean isReconciled,
                                            LocalDate from, LocalDate to, Pageable pageable);

    /** Latest transactions (newest first) with the running balance of their account. */
    List<BankTransactionResponseDto> recent(Long bankAccountId, int limit);

    BankTransactionResponseDto getById(Long id);

    /**
     * Records a deposit or withdrawal and updates the bank balance. With a contra account the
     * matching journal entry is posted too (deposit: Dr bank GL / Cr contra; withdrawal: the reverse).
     */
    BankTransactionResponseDto create(BankTransactionRequestDto request);
}
