package com.famari.common.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * Access to the current HTTP request (client IP, user agent, URL) from any layer.
 */
public final class RequestUtil {

    private RequestUtil() {
    }

    public static Optional<HttpServletRequest> currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return Optional.of(attrs.getRequest());
        }
        return Optional.empty();
    }

    /** First address of X-Forwarded-For when behind a proxy, else the socket address. */
    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtil.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    public static String clientIp() {
        return currentRequest().map(RequestUtil::clientIp).orElse(null);
    }

    public static String userAgent() {
        return currentRequest().map(r -> truncate(r.getHeader("User-Agent"), 500)).orElse(null);
    }

    public static String url() {
        return currentRequest().map(r -> {
            String query = r.getQueryString();
            return truncate(r.getRequestURI() + (query == null ? "" : "?" + query), 500);
        }).orElse(null);
    }

    private static String truncate(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
