package com.famari.uaa.security;

import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import com.famari.uaa.constants.SecurityConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 401 for requests without a valid token.
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SecurityResponseWriter writer;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        Object reason = request.getAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE);
        if (reason != null) {
            writer.write(request, response, HttpServletResponse.SC_UNAUTHORIZED, ResponseCode.INVALID_TOKEN, reason.toString());
        } else {
            writer.write(request, response, HttpServletResponse.SC_UNAUTHORIZED, ResponseCode.UNAUTHORIZED, ResponseMessage.UNAUTHORIZED);
        }
    }
}
