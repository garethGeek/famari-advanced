package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 400 - the request is not acceptable (wrong combination of values, bad dates, etc.). */
public class BadRequestException extends BaseException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST);
    }
}
