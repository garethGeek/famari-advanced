package com.famari.uaa.service.user;

import com.famari.uaa.entity.user.User;
import com.famari.uaa.enums.user.UserTokenType;

/**
 * One-time email tokens (password reset, email verification).
 */
public interface UserTokenService {

    /** Invalidates older tokens of the same type and returns a new raw token (only its hash is stored). */
    String create(User user, UserTokenType type, int validMinutes);

    /** Marks the token used and returns its user, or throws BadRequestException when invalid/expired/used. */
    User consume(String rawToken, UserTokenType type);
}
