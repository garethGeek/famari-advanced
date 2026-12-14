package com.famari.common.util;

import com.famari.common.constants.AppConstants;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Builds a safe Pageable from request parameters (zero-based page, size capped at MAX_PAGE_SIZE).
 */
public final class PageUtil {

    private PageUtil() {
    }

    public static Pageable of(int page, int size) {
        return of(page, size, AppConstants.DEFAULT_SORT_BY, AppConstants.DEFAULT_SORT_DIRECTION);
    }

    public static Pageable of(int page, int size, String sortBy, String direction) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? Integer.parseInt(AppConstants.DEFAULT_PAGE_SIZE) : Math.min(size, AppConstants.MAX_PAGE_SIZE);
        String safeSortBy = StringUtil.isBlank(sortBy) ? AppConstants.DEFAULT_SORT_BY : sortBy.trim();
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(safePage, safeSize, Sort.by(dir, safeSortBy));
    }

    /** Unpaged but sorted, for exports and small lookups. */
    public static Sort sort(String sortBy, String direction) {
        String safeSortBy = StringUtil.isBlank(sortBy) ? AppConstants.DEFAULT_SORT_BY : sortBy.trim();
        return Sort.by("asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC, safeSortBy);
    }
}
