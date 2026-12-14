package com.famari.common.util;

/**
 * Tanzanian phone number formatting (same rules as the PHP SmsService::formatPhoneNumber).
 */
public final class PhoneNumberUtil {

    private PhoneNumberUtil() {
    }

    /**
     * Converts 0712345678, +255712345678, 712345678 or 255712345678 into 255712345678.
     * Returns null for blank input.
     */
    public static String toInternational(String phone) {
        if (StringUtil.isBlank(phone)) {
            return null;
        }
        String digits = phone.replaceAll("\\D", "");
        if (digits.startsWith("255")) {
            return digits;
        }
        if (digits.startsWith("0")) {
            return "255" + digits.substring(1);
        }
        if (digits.length() == 9) {
            return "255" + digits;
        }
        return digits;
    }

    /** True for a 12-digit 255XXXXXXXXX number after formatting. */
    public static boolean isValidTanzanian(String phone) {
        String formatted = toInternational(phone);
        return formatted != null && formatted.matches("255\\d{9}");
    }
}
