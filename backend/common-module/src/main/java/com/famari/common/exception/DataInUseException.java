package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 409 - the record is referenced by other records and cannot be deleted/changed. */
public class DataInUseException extends BaseException {

    public DataInUseException(String message) {
        super(message, HttpStatus.CONFLICT, ResponseCode.DATA_IN_USE);
    }
}
