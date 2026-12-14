package com.famari.uaa.security;

import com.famari.common.constants.ResponseCode;
import com.famari.common.security.AuthenticatedUser;
import com.famari.uaa.config.SecurityProperties;
import com.famari.uaa.constants.SecurityConstants;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.repository.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Reads "Authorization: Bearer &lt;token&gt;", checks it, loads the user (enabled, token version,
 * roles, permissions) and puts an {@link AuthenticatedUser} in the security context.
 * Authorities = "ROLE_&lt;role&gt;" for each role + each permission name (ready for when permissions are enforced).
 * Not a Spring bean on purpose (SecurityConfig creates it) so it is not registered twice as a servlet filter.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final SecurityProperties properties;
    private final SecurityResponseWriter writer;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository,
                                   SecurityProperties properties, SecurityResponseWriter writer) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.properties = properties;
        this.writer = writer;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(SecurityConstants.AUTH_HEADER);
        if (header == null || !header.startsWith(SecurityConstants.BEARER_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.substring(SecurityConstants.BEARER_PREFIX.length()).trim();
        try {
            Claims claims = jwtService.parse(token);
            if (!SecurityConstants.TYPE_ACCESS.equals(claims.get(SecurityConstants.CLAIM_TYPE, String.class))) {
                request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "Invalid token type");
                chain.doFilter(request, response);
                return;
            }
            Optional<User> found = userRepository.findWithRolesById(Long.valueOf(claims.getSubject()));
            Integer version = claims.get(SecurityConstants.CLAIM_VERSION, Integer.class);
            if (found.isEmpty()) {
                request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "User no longer exists");
            } else if (!Boolean.TRUE.equals(found.get().getEnabled())) {
                request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "This account is disabled");
            } else if (version == null || !version.equals(found.get().getTokenVersion())) {
                request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "Session has ended. Please log in again");
            } else {
                User user = found.get();
                if (properties.isRequireVerifiedEmail() && !user.isEmailVerified() && !matches(request, SecurityConstants.UNVERIFIED_ALLOWED_PATHS)) {
                    writer.write(request, response, HttpServletResponse.SC_FORBIDDEN, ResponseCode.EMAIL_NOT_VERIFIED,
                            "Your email address is not verified. Please verify it to continue");
                    return;
                }
                if (Boolean.TRUE.equals(user.getMustChangePassword()) && !matches(request, SecurityConstants.PASSWORD_CHANGE_ALLOWED_PATHS)) {
                    writer.write(request, response, HttpServletResponse.SC_FORBIDDEN, ResponseCode.PASSWORD_CHANGE_REQUIRED,
                            "You must change your password before you continue");
                    return;
                }
                authenticate(request, user);
            }
        } catch (ExpiredJwtException ex) {
            request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "Token has expired");
        } catch (JwtException | IllegalArgumentException ex) {
            request.setAttribute(SecurityConstants.AUTH_ERROR_ATTRIBUTE, "Invalid token");
        }
        chain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, User user) {
        List<String> roleNames = user.getRoles().stream().map(Role::getName).sorted().toList();
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            role.getPermissions().forEach(p -> authorities.add(new SimpleGrantedAuthority(p.getName())));
        }
        AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getName(), user.getEmail(), roleNames);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(principal, null, authorities.stream().distinct().toList());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private boolean matches(HttpServletRequest request, String[] patterns) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return Arrays.stream(patterns).anyMatch(p -> pathMatcher.match(p, path));
    }
}
