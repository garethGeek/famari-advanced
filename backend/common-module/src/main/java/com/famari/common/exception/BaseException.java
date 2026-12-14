package com.famari.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Parent of every exception the services throw on purpose.
 * GlobalExceptionHandler turns it into an ErrorResponse with the given HTTP status and code.
 */
@Getter
public abstract class BaseException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final int code;

    protected BaseException(String message, HttpStatus httpStatus, int code) {
        super(message);
        this.httpStatus = httpStatus;
        this.code = code;
    }

    protected BaseException(String message, HttpStatus httpStatus, int code, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
        this.code = code;
    }
}
