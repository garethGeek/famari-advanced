package com.famari.common.response;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Paginated list response. Page numbers are zero-based (first page = 0).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PageResponse<T> {

    private boolean status;
    private int code;
    private String description;
    private List<T> data;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public static <T> PageResponse<T> success(Page<T> page) {
        return success(page, ResponseMessage.SUCCESS);
    }

    public static <T> PageResponse<T> success(Page<T> page, String description) {
        return PageResponse.<T>builder()
                .status(true)
                .code(ResponseCode.SUCCESS)
                .description(description)
                .data(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
