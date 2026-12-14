package com.famari.common.util;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Reusable JPA Specifications for list/search endpoints. Every helper ignores null/blank
 * values, so filters can be combined freely:
 * <pre>
 *   Specification&lt;Trip&gt; spec = Specification.where(SpecificationUtil.&lt;Trip&gt;search(term, "origin", "destination", "vehicle.registrationNumber"))
 *           .and(SpecificationUtil.equal("status", status))
 *           .and(SpecificationUtil.equal("vehicle.id", vehicleId))
 *           .and(SpecificationUtil.dateTimeBetween("departureTime", from, to));
 * </pre>
 * Dotted paths ("vehicle.registrationNumber") are joined with LEFT JOIN.
 */
public final class SpecificationUtil {

    private SpecificationUtil() {
    }

    /** Case-insensitive "contains" over several string fields, combined with OR. */
    public static <T> Specification<T> search(String term, String... fields) {
        return (root, query, cb) -> {
            if (StringUtil.isBlank(term) || fields.length == 0) {
                return null;
            }
            String pattern = StringUtil.likePattern(term);
            List<Predicate> predicates = new ArrayList<>();
            for (String field : fields) {
                Expression<String> path = path(root, field).as(String.class);
                predicates.add(cb.like(cb.lower(path), pattern));
            }
            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }

    public static <T> Specification<T> equal(String field, Object value) {
        return (root, query, cb) -> {
            if (value == null || (value instanceof String s && s.isBlank())) {
                return null;
            }
            return cb.equal(path(root, field), value);
        };
    }

    public static <T> Specification<T> in(String field, Collection<?> values) {
        return (root, query, cb) -> {
            if (values == null || values.isEmpty()) {
                return null;
            }
            return path(root, field).in(values);
        };
    }

    public static <T> Specification<T> isTrue(String field, Boolean value) {
        return (root, query, cb) -> {
            if (value == null) {
                return null;
            }
            return cb.equal(path(root, field), value);
        };
    }

    /** from <= field <= to on a LocalDate column; either bound may be null. */
    public static <T> Specification<T> dateBetween(String field, LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            Path<LocalDate> path = path(root, field);
            if (from != null && to != null) {
                return cb.between(path, from, to);
            }
            if (from != null) {
                return cb.greaterThanOrEqualTo(path, from);
            }
            if (to != null) {
                return cb.lessThanOrEqualTo(path, to);
            }
            return null;
        };
    }

    /** Whole days from..to on a LocalDateTime column; either bound may be null. */
    public static <T> Specification<T> dateTimeBetween(String field, LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            Path<LocalDateTime> path = path(root, field);
            if (from != null && to != null) {
                return cb.between(path, DateUtil.startOfDay(from), DateUtil.endOfDay(to));
            }
            if (from != null) {
                return cb.greaterThanOrEqualTo(path, DateUtil.startOfDay(from));
            }
            if (to != null) {
                return cb.lessThanOrEqualTo(path, DateUtil.endOfDay(to));
            }
            return null;
        };
    }

    @SuppressWarnings("unchecked")
    private static <Y> Path<Y> path(Root<?> root, String field) {
        if (!field.contains(".")) {
            return root.get(field);
        }
        String[] parts = field.split("\\.");
        From<?, ?> from = root;
        for (int i = 0; i < parts.length - 1; i++) {
            from = join(from, parts[i]);
        }
        return from.get(parts[parts.length - 1]);
    }

    private static From<?, ?> join(From<?, ?> from, String attribute) {
        // Reuse an existing join so OR-ed search fields on the same relation do not duplicate rows
        return from.getJoins().stream()
                .filter(j -> j.getAttribute().getName().equals(attribute))
                .findFirst()
                .<From<?, ?>>map(j -> j)
                .orElseGet(() -> from.join(attribute, JoinType.LEFT));
    }
}
