package com.famari.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Body of every failed request: { status:false, code, description, errors[], path, timestamp }.
 * "errors" lists field-level validation problems when there are any.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    @Builder.Default
    private boolean status = false;
    private int code;
    private String description;
    private List<FieldErrorResponse> errors;
    private String path;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
