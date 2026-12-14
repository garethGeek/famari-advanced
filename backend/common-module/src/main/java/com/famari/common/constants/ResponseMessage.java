package com.famari.common.constants;

/**
 * Standard texts used in the "description" field of responses.
 */
public final class ResponseMessage {

    private ResponseMessage() {
    }

    public static final String SUCCESS = "Success";
    public static final String FAILURE = "Failure";
    public static final String CREATED = "Record created successfully";
    public static final String UPDATED = "Record updated successfully";
    public static final String DELETED = "Record deleted successfully";
    public static final String NOT_FOUND = "Record not found";
    public static final String DUPLICATE = "Record already exists";
    public static final String DATA_IN_USE = "Record is in use by other records and cannot be changed or deleted";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String MALFORMED_REQUEST = "Malformed request body";
    public static final String UNAUTHORIZED = "Authentication is required to access this resource";
    public static final String BAD_CREDENTIALS = "Invalid email or password";
    public static final String RESTRICTED_ACCESS = "You do not have permission to perform this action";
    public static final String METHOD_NOT_ALLOWED = "HTTP method not allowed for this resource";
    public static final String INTERNAL_ERROR = "An unexpected error occurred. Please try again or contact support";
}
