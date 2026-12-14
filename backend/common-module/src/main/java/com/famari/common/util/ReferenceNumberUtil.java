package com.famari.common.util;

/**
 * Builds human-readable reference numbers such as JC202612070001, REQ202612070001,
 * PO-202612-0001, INV-2026-000001 (formats copied from the PHP system).
 * <p>
 * Typical use in a service:
 * <pre>
 *   String prefix = "JC" + LocalDate.now().format(DateUtil.YYYYMMDD);
 *   String last = repository.findTopByJobNumberStartingWithOrderByJobNumberDesc(prefix)
 *                           .map(JobCard::getJobNumber).orElse(null);
 *   String next = ReferenceNumberUtil.next(prefix, last, 4);
 * </pre>
 */
public final class ReferenceNumberUtil {

    private ReferenceNumberUtil() {
    }

    /** prefix + zero-padded sequence, e.g. ("INV-2026-", 7, 6) -> INV-2026-000007. */
    public static String build(String prefix, long sequence, int padding) {
        return prefix + String.format("%0" + padding + "d", sequence);
    }

    /**
     * Next number after lastNumber for the same prefix. When lastNumber is null or does not
     * start with prefix, the sequence starts at 1.
     */
    public static String next(String prefix, String lastNumber, int padding) {
        return build(prefix, nextSequence(prefix, lastNumber), padding);
    }

    public static long nextSequence(String prefix, String lastNumber) {
        if (lastNumber == null || !lastNumber.startsWith(prefix)) {
            return 1;
        }
        String tail = lastNumber.substring(prefix.length()).replaceAll("\\D", "");
        if (tail.isEmpty()) {
            return 1;
        }
        try {
            return Long.parseLong(tail) + 1;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}
