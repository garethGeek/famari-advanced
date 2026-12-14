package com.famari.notification.dto.sms;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Result of a call to the SMS gateway. Sending never throws: check success.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmsResultDto {

    private boolean success;
    /** Parsed gateway response (JSON object/array) or raw text. */
    private Object data;
    private String error;

    public static SmsResultDto ok(Object data) {
        return new SmsResultDto(true, data, null);
    }

    public static SmsResultDto failed(String error) {
        return new SmsResultDto(false, null, error);
    }
}
