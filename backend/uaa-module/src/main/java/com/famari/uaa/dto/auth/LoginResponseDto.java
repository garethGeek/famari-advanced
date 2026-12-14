package com.famari.uaa.dto.auth;

import com.famari.uaa.dto.user.UserResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Tokens returned by login, refresh, register and password change.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String accessToken;
    private String refreshToken;
    @Builder.Default
    private String tokenType = "Bearer";
    /** Seconds until the access token expires. */
    private long expiresIn;
    private UserResponseDto user;
}
