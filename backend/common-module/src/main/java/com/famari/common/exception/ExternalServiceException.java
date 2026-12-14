package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 502 - an external system (SMS gateway, ZKTeco device, ...) failed or could not be reached. */
public class ExternalServiceException extends BaseException {

    public ExternalServiceException(String message) {
        super(message, HttpStatus.BAD_GATEWAY, ResponseCode.EXTERNAL_SERVICE_ERROR);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_GATEWAY, ResponseCode.EXTERNAL_SERVICE_ERROR, cause);
    }
}
