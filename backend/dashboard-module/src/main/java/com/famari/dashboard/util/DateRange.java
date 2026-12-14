package com.famari.dashboard.util;

import com.famari.common.util.DateUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Inclusive range of whole days. Use {@link #from()}/{@link #to()} for DATE columns and
 * {@link #startInclusive()}/{@link #endExclusive()} for DATETIME columns (createdAt &gt;= start and &lt; end).
 */
public record DateRange(LocalDate from, LocalDate to) {

    public static DateRange day(LocalDate date) {
        return new DateRange(date, date);
    }

    public static DateRange month(LocalDate date) {
        return new DateRange(DateUtil.startOfMonth(date), DateUtil.endOfMonth(date));
    }

    public static DateRange previousMonth(LocalDate date) {
        return month(date.minusMonths(1));
    }

    public LocalDateTime startInclusive() {
        return from.atStartOfDay();
    }

    public LocalDateTime endExclusive() {
        return to.plusDays(1).atStartOfDay();
    }
}
