package com.famari.common.response;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Collections;
import java.util.List;

/**
 * Non-paginated list response: { status, code, description, totalElements, data[] }.
 * Used for dropdown lookups and small lists.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ListResponse<T> {

    private boolean status;
    private int code;
    private String description;
    private long totalElements;
    private List<T> data;

    public static <T> ListResponse<T> success(List<T> data) {
        return success(data, ResponseMessage.SUCCESS);
    }

    public static <T> ListResponse<T> success(List<T> data, String description) {
        List<T> safe = data == null ? Collections.emptyList() : data;
        return new ListResponse<>(true, ResponseCode.SUCCESS, description, safe.size(), safe);
    }

    public static <T> ListResponse<T> failure(int code, String description) {
        return new ListResponse<>(false, code, description, 0, Collections.emptyList());
    }
}
