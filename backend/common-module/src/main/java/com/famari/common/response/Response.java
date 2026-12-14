package com.famari.common.response;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Single-object response: { status, code, description, data }.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Response<T> {

    private boolean status;
    private int code;
    private String description;
    private T data;

    public static <T> Response<T> success(T data) {
        return new Response<>(true, ResponseCode.SUCCESS, ResponseMessage.SUCCESS, data);
    }

    public static <T> Response<T> success(T data, String description) {
        return new Response<>(true, ResponseCode.SUCCESS, description, data);
    }

    public static <T> Response<T> success(String description) {
        return new Response<>(true, ResponseCode.SUCCESS, description, null);
    }

    public static <T> Response<T> failure(int code, String description) {
        return new Response<>(false, code, description, null);
    }
}
