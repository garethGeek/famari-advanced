package com.famari.finance.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds the "details" map of an audit-log line. Unlike Map.of it keeps insertion order and allows null values.
 * <pre>
 *   auditTrail.log("income.created", "Income", id, AuditDetails.of("income_number", number, "amount", net));
 * </pre>
 */
public final class AuditDetails {

    private AuditDetails() {
    }

    public static Map<String, Object> of(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("AuditDetails.of expects key/value pairs");
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }
}
