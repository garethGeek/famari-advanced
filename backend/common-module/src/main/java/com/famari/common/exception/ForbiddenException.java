package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 403 - logged in, but not allowed to do this. */
public class ForbiddenException extends BaseException {

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, ResponseCode.RESTRICTED_ACCESS);
    }

    public ForbiddenException(String message, int code) {
        super(message, HttpStatus.FORBIDDEN, code);
    }
}
