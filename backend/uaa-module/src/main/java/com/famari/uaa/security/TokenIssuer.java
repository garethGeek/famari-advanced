package com.famari.uaa.security;

import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.mapper.user.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Builds the login response (access + refresh token + user). Call inside a transaction.
 */
@Component
@RequiredArgsConstructor
public class TokenIssuer {

    private final JwtService jwtService;
    private final UserMapper userMapper;

    public LoginResponseDto issue(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        return LoginResponseDto.builder()
                .accessToken(jwtService.generateAccessToken(user, roles))
                .refreshToken(jwtService.generateRefreshToken(user))
                .expiresIn(jwtService.accessTokenSeconds())
                .user(userMapper.toDto(user))
                .build();
    }
}
