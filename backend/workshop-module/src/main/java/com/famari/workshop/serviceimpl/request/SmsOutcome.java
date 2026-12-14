package com.famari.workshop.serviceimpl.request;

/**
 * What happened to a workflow SMS: not attempted (no phone), sent, or failed with an error.
 */
public record SmsOutcome(boolean attempted, boolean success, String error) {

    public static SmsOutcome skipped() {
        return new SmsOutcome(false, false, null);
    }

    public static SmsOutcome sent() {
        return new SmsOutcome(true, true, null);
    }

    public static SmsOutcome failed(String error) {
        return new SmsOutcome(true, false, error == null || error.isBlank() ? "Unknown error" : error);
    }
}
