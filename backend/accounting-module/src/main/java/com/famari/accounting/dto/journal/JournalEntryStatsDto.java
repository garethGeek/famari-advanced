package com.famari.accounting.dto.journal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** PHP journalEntries(): totalEntries, postedEntries, unpostedEntries (drafts). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JournalEntryStatsDto {

    private long totalEntries;
    private long postedEntries;
    private long draftEntries;
    private long reversedEntries;
}
