package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import org.springframework.http.HttpStatus;

/**
 * 422 - a business/workflow rule blocks the action,
 * e.g. approving a requisition that is not pending approval.
 */
public class InvalidStateException extends BaseException {

    public InvalidStateException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY, ResponseCode.INVALID_STATE);
    }

    public InvalidStateException(String message, int code) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY, code);
    }
}
