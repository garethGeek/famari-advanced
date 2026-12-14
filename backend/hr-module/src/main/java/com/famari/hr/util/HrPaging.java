package com.famari.hr.util;

import com.famari.common.util.PageUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Safe page/size (common PageUtil limits) with a fixed sort, or unsorted for grouped queries. */
public final class HrPaging {

    private HrPaging() {
    }

    public static Pageable sorted(int page, int size, Sort sort) {
        Pageable safe = PageUtil.of(page, size);
        return PageRequest.of(safe.getPageNumber(), safe.getPageSize(), sort);
    }

    public static Pageable unsorted(int page, int size) {
        return sorted(page, size, Sort.unsorted());
    }
}
