package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 401 - not logged in, bad credentials, or an invalid/expired token. */
public class UnauthorizedException extends BaseException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, ResponseCode.UNAUTHORIZED);
    }

    public UnauthorizedException(String message, int code) {
        super(message, HttpStatus.UNAUTHORIZED, code);
    }
}
