package com.famari.hr.service.zkteco;

import com.famari.common.exception.ExternalServiceException;

/**
 * The connection to a device failed (unreachable, timed out, lost or garbled), so the session can
 * no longer be used. Other {@link ExternalServiceException}s from a session mean the device refused
 * one command while the connection is still fine.
 */
public class ZkConnectionException extends ExternalServiceException {

    public ZkConnectionException(String message) {
        super(message);
    }

    public ZkConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
