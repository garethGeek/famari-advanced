package com.famari.dashboard.repository.dashboard;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Helpers for the dashboard's read-only JPQL queries (COUNT / SUM / GROUP BY and short lists).
 * Entity names in JPQL are the Java class names (docs/ENTITY_MAP.md). Results are never whole tables.
 */
public abstract class AggregateQuerySupport {

    @PersistenceContext
    private EntityManager entityManager;

    /** Runs a {@code select count(...)} query. */
    protected long count(String jpql, Map<String, ?> params) {
        Object result = single(jpql, params);
        return result == null ? 0L : ((Number) result).longValue();
    }

    protected long count(String jpql) {
        return count(jpql, Map.of());
    }

    /** Runs a {@code select sum(...)} query; null (no rows) becomes zero. */
    protected BigDecimal sum(String jpql, Map<String, ?> params) {
        return toBigDecimal(single(jpql, params));
    }

    protected BigDecimal sum(String jpql) {
        return sum(jpql, Map.of());
    }

    /** Runs a query that selects several aggregates and returns one row. */
    protected Object[] row(String jpql, Map<String, ?> params) {
        Object result = single(jpql, params);
        return result instanceof Object[] values ? values : new Object[]{result};
    }

    /** Runs a query returning several rows of several columns (GROUP BY). */
    @SuppressWarnings("unchecked")
    protected List<Object[]> rows(String jpql, Map<String, ?> params) {
        var query = entityManager.createQuery(jpql);
        params.forEach(query::setParameter);
        return (List<Object[]>) query.getResultList();
    }

    /** Runs an entity query, returning at most {@code limit} results. */
    protected <T> List<T> list(String jpql, Class<T> type, Map<String, ?> params, int limit) {
        TypedQuery<T> query = entityManager.createQuery(jpql, type);
        params.forEach(query::setParameter);
        if (limit > 0) {
            query.setMaxResults(limit);
        }
        return query.getResultList();
    }

    protected static long toLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    /** Any numeric aggregate (Long from SUM of integers, BigDecimal, Double…) as BigDecimal; null as zero. */
    protected static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Long || value instanceof Integer || value instanceof Short) {
            return BigDecimal.valueOf(((Number) value).longValue());
        }
        return new BigDecimal(value.toString());
    }

    private Object single(String jpql, Map<String, ?> params) {
        var query = entityManager.createQuery(jpql);
        params.forEach(query::setParameter);
        List<?> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
