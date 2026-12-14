package com.famari.accounting.service.journal;

import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.uaa.entity.user.User;

import java.time.LocalDate;
import java.util.List;

/**
 * Double-entry core shared by the accounting services: journal numbers, posting to account
 * balances and system-generated entries (reversals, depreciation, bank transactions).
 */
public interface JournalPostingService {

    /** Next "JE-{year}-000001" number (PHP: 'JE-' . date('Y') . '-' . 6-digit sequence). */
    String nextJournalNumber();

    /** The signed-in user as a User reference (journal_entries.created_by_user_id is required). */
    User currentUser();

    /** Adds the entry's debits/credits to the current balances of its accounts (PHP JournalEntry::post). */
    void applyToBalances(JournalEntry entry);

    /**
     * Creates a balanced journal entry and posts it at once.
     *
     * @throws com.famari.common.exception.BadRequestException when the lines are not balanced
     */
    JournalEntry createPosted(LocalDate transactionDate, String description, String referenceType, Long referenceId,
                              List<PostingLine> lines);
}
