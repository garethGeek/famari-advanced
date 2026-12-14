package com.famari.accounting.service.journal;

import com.famari.accounting.dto.journal.JournalEntryRequestDto;
import com.famari.accounting.dto.journal.JournalEntryResponseDto;
import com.famari.accounting.dto.journal.JournalEntryStatsDto;
import com.famari.accounting.dto.journal.JournalReverseRequestDto;
import com.famari.accounting.enums.journal.JournalEntryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface JournalEntryService {

    Page<JournalEntryResponseDto> search(String search, JournalEntryStatus status, String referenceType,
                                         LocalDate from, LocalDate to, Pageable pageable);

    JournalEntryStatsDto stats();

    JournalEntryResponseDto getById(Long id);

    /** Saves a balanced draft entry. */
    JournalEntryResponseDto create(JournalEntryRequestDto request);

    /** Draft -> posted; updates the account balances. */
    JournalEntryResponseDto post(Long id);

    /** Posted -> reversed, by posting an opposite entry. */
    JournalEntryResponseDto reverse(Long id, JournalReverseRequestDto request);

    /** Deletes a draft entry. */
    void delete(Long id);
}
