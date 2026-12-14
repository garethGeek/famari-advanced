package com.famari.common.exception;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import com.famari.common.response.ErrorResponse;
import com.famari.common.response.FieldErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Turns every exception into the standard ErrorResponse body with the right HTTP status.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Pattern PG_KEY_PATTERN = Pattern.compile("Key \\(([^)]+)\\)=");

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBase(BaseException ex, HttpServletRequest request) {
        if (ex.getHttpStatus().is5xxServerError()) {
            log.error("{} on {}: {}", ex.getClass().getSimpleName(), request.getRequestURI(), ex.getMessage(), ex);
        }
        return build(ex.getHttpStatus(), ex.getCode(), ex.getMessage(), null, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldErrorResponse> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldErrorResponse(fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()))
                .collect(Collectors.toList());
        ex.getBindingResult().getGlobalErrors().forEach(ge ->
                errors.add(new FieldErrorResponse(ge.getObjectName(), ge.getDefaultMessage(), null)));
        return build(HttpStatus.BAD_REQUEST, ResponseCode.INVALID_REQUEST, ResponseMessage.VALIDATION_FAILED, errors, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidation(HandlerMethodValidationException ex, HttpServletRequest request) {
        List<FieldErrorResponse> errors = ex.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .map(msg -> new FieldErrorResponse(null, msg, null))
                .collect(Collectors.toList());
        return build(HttpStatus.BAD_REQUEST, ResponseCode.INVALID_REQUEST, ResponseMessage.VALIDATION_FAILED, errors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<FieldErrorResponse> errors = ex.getConstraintViolations().stream()
                .map(v -> new FieldErrorResponse(v.getPropertyPath().toString(), v.getMessage(), v.getInvalidValue()))
                .collect(Collectors.toList());
        return build(HttpStatus.BAD_REQUEST, ResponseCode.INVALID_REQUEST, ResponseMessage.VALIDATION_FAILED, errors, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String description = ResponseMessage.MALFORMED_REQUEST;
        if (ex.getCause() instanceof InvalidFormatException ife && ife.getTargetType() != null) {
            String field = ife.getPath().isEmpty() ? "value" : ife.getPath().get(ife.getPath().size() - 1).getFieldName();
            description = "Invalid value '" + ife.getValue() + "' for field '" + field + "'";
            if (ife.getTargetType().isEnum()) {
                description += ". Allowed values: " + Arrays.toString(ife.getTargetType().getEnumConstants());
            }
        }
        return build(HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST, description, null, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String description = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        if (ex.getRequiredType() != null && ex.getRequiredType().isEnum()) {
            description += ". Allowed values: " + Arrays.toString(ex.getRequiredType().getEnumConstants());
        }
        return build(HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST, description, null, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ResponseCode.BAD_REQUEST,
                "Missing required parameter '" + ex.getParameterName() + "'", null, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        SQLException sql = findSqlException(ex);
        String state = sql != null ? sql.getSQLState() : null;
        String detail = sql != null ? sql.getMessage() : ex.getMostSpecificCause().getMessage();
        if ("23505".equals(state)) {
            return build(HttpStatus.CONFLICT, ResponseCode.DUPLICATE,
                    "Duplicate value" + keyName(detail) + ". A record with the same value already exists", null, request);
        }
        if ("23503".equals(state)) {
            return build(HttpStatus.CONFLICT, ResponseCode.DATA_IN_USE, ResponseMessage.DATA_IN_USE, null, request);
        }
        if ("23502".equals(state)) {
            return build(HttpStatus.BAD_REQUEST, ResponseCode.INVALID_REQUEST, "A required value is missing", null, request);
        }
        log.warn("Data integrity violation on {}: {}", request.getRequestURI(), detail);
        return build(HttpStatus.CONFLICT, ResponseCode.DATA_IN_USE, "The data violates a database rule", null, request);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ResponseCode.UNAUTHORIZED, ResponseMessage.BAD_CREDENTIALS, null, request);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabled(DisabledException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ResponseCode.ACCOUNT_DISABLED, "This account is disabled", null, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ResponseCode.UNAUTHORIZED, ResponseMessage.UNAUTHORIZED, null, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ResponseCode.RESTRICTED_ACCESS, ResponseMessage.RESTRICTED_ACCESS, null, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ResponseCode.METHOD_NOT_ALLOWED, ResponseMessage.METHOD_NOT_ALLOWED, null, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ResponseCode.NO_RECORD_FOUND, "Endpoint not found", null, request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleUploadSize(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE, ResponseCode.BAD_REQUEST, "Uploaded file is too large", null, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ResponseCode.FAILURE, ResponseMessage.INTERNAL_ERROR, null, request);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, int code, String description,
                                                List<FieldErrorResponse> errors, HttpServletRequest request) {
        ErrorResponse body = ErrorResponse.builder()
                .code(code)
                .description(description)
                .errors(errors == null || errors.isEmpty() ? null : errors)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(status).body(body);
    }

    private SQLException findSqlException(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof SQLException sql) {
                return sql;
            }
            current = current.getCause();
        }
        return null;
    }

    private String keyName(String detail) {
        if (detail == null) {
            return "";
        }
        Matcher matcher = PG_KEY_PATTERN.matcher(detail);
        return matcher.find() ? " for '" + matcher.group(1) + "'" : "";
    }
}
