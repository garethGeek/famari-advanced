package com.famari.fleet.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

/**
 * Keeps only whitelisted sort properties so an unknown "sortBy" request parameter
 * falls back to a default order instead of failing with a 500.
 * Adds "id" as a tie-breaker so paging is stable. Used by the fleet and fuel modules.
 */
public final class SortGuard {

    private SortGuard() {
    }

    public static Pageable restrict(Pageable pageable, Set<String> allowed, String fallbackProperty) {
        List<Sort.Order> orders = pageable.getSort().stream()
                .filter(order -> allowed.contains(order.getProperty()))
                .toList();
        Sort sort;
        if (orders.isEmpty()) {
            Sort.Direction direction = pageable.getSort().stream()
                    .findFirst()
                    .map(Sort.Order::getDirection)
                    .orElse(Sort.Direction.DESC);
            sort = Sort.by(direction, fallbackProperty);
        } else {
            sort = Sort.by(orders);
        }
        if (sort.getOrderFor("id") == null) {
            Sort.Direction tieBreak = sort.stream().findFirst().map(Sort.Order::getDirection).orElse(Sort.Direction.DESC);
            sort = sort.and(Sort.by(tieBreak, "id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
