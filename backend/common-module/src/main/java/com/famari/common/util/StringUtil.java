package com.famari.common.util;

import java.util.Locale;

/**
 * Small string helpers.
 */
public final class StringUtil {

    private StringUtil() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean hasText(String value) {
        return !isBlank(value);
    }

    /** Trims, and turns "" into null. */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** "in_progress" / "IN_PROGRESS" -> "In Progress". */
    public static String humanize(String value) {
        if (isBlank(value)) {
            return value;
        }
        String[] parts = value.replace('-', '_').toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    /** Lower-case "like" pattern for case-insensitive contains searches: "%term%". */
    public static String likePattern(String term) {
        return "%" + term.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
