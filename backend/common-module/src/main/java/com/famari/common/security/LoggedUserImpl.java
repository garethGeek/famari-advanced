package com.famari.common.security;

import com.famari.common.constants.AppConstants;
import com.famari.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoggedUserImpl implements LoggedUser {

    @Override
    public Optional<AuthenticatedUser> getInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    @Override
    public AuthenticatedUser require() {
        return getInfo().orElseThrow(() -> new UnauthorizedException("You must be logged in to perform this action"));
    }

    @Override
    public Long getId() {
        return getInfo().map(AuthenticatedUser::id).orElse(null);
    }

    @Override
    public String getUsername() {
        return getInfo().map(AuthenticatedUser::email).orElse(AppConstants.SYSTEM_USER);
    }
}
