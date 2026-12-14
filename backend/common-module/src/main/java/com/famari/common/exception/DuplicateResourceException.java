package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 409 - a record with the same unique value already exists. */
public class DuplicateResourceException extends BaseException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT, ResponseCode.DUPLICATE);
    }
}
