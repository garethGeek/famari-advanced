package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/** 404 - the requested record does not exist. */
public class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND, ResponseCode.NO_RECORD_FOUND);
    }

    public ResourceNotFoundException(String resource, Object id) {
        this(resource + " not found with id " + id);
    }
}
