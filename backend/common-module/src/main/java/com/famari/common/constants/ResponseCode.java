package com.famari.common.constants;

/**
 * Application response codes returned in the "code" field of every response body.
 * The HTTP status is still set correctly; these codes give the client a finer reason.
 */
public final class ResponseCode {

    private ResponseCode() {
    }

    public static final int SUCCESS = 6000;
    public static final int INVALID_REQUEST = 6001;
    public static final int BAD_REQUEST = 6002;
    public static final int UNAUTHORIZED = 6003;
    public static final int NO_RECORD_FOUND = 6004;
    public static final int FAILURE = 6005;
    public static final int DUPLICATE = 6006;
    public static final int DATA_IN_USE = 6007;
    public static final int METHOD_NOT_ALLOWED = 6008;
    public static final int RESTRICTED_ACCESS = 6009;
    /** A workflow/business rule blocks the action (e.g. approving a requisition that is not pending). */
    public static final int INVALID_STATE = 6010;
    public static final int INSUFFICIENT_STOCK = 6011;
    /** An external system (SMS gateway, ZKTeco device, GPS device) failed or is unreachable. */
    public static final int EXTERNAL_SERVICE_ERROR = 6012;
    public static final int ACCOUNT_DISABLED = 6013;
    public static final int INVALID_TOKEN = 6014;
    public static final int EMAIL_NOT_VERIFIED = 6015;
    /** The user must change the password (first login or reset by an admin) before using the rest of the API. */
    public static final int PASSWORD_CHANGE_REQUIRED = 6016;
}
