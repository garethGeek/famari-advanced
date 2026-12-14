package com.famari.uaa.security;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 for logged-in users who are not allowed to do something.
 */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final SecurityResponseWriter writer;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex) throws IOException {
        writer.write(request, response, HttpServletResponse.SC_FORBIDDEN, ResponseCode.RESTRICTED_ACCESS, ResponseMessage.RESTRICTED_ACCESS);
    }
}
