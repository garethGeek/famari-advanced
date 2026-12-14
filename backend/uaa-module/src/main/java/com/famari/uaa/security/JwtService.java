package com.famari.uaa.security;

import com.famari.uaa.config.SecurityProperties;
import com.famari.uaa.constants.SecurityConstants;
import com.famari.uaa.entity.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

/**
 * Creates and checks the HMAC-SHA signed JWT access and refresh tokens.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final SecurityProperties properties;
    private SecretKey key;

    @PostConstruct
    void init() {
        String secret = properties.getJwt().getSecret();
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.security.jwt.secret (JWT_SECRET) must be set and at least 32 characters long");
        }
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user, List<String> roles) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(SecurityConstants.ISSUER)
                .subject(String.valueOf(user.getId()))
                .claim(SecurityConstants.CLAIM_EMAIL, user.getEmail())
                .claim(SecurityConstants.CLAIM_NAME, user.getName())
                .claim(SecurityConstants.CLAIM_ROLES, roles)
                .claim(SecurityConstants.CLAIM_VERSION, user.getTokenVersion())
                .claim(SecurityConstants.CLAIM_TYPE, SecurityConstants.TYPE_ACCESS)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.getJwt().getAccessTokenMinutes(), ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(SecurityConstants.ISSUER)
                .subject(String.valueOf(user.getId()))
                .claim(SecurityConstants.CLAIM_VERSION, user.getTokenVersion())
                .claim(SecurityConstants.CLAIM_TYPE, SecurityConstants.TYPE_REFRESH)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.getJwt().getRefreshTokenDays(), ChronoUnit.DAYS)))
                .signWith(key)
                .compact();
    }

    /**
     * Verifies signature, issuer and expiry.
     *
     * @throws io.jsonwebtoken.ExpiredJwtException when expired
     * @throws io.jsonwebtoken.JwtException        when invalid
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(SecurityConstants.ISSUER)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long accessTokenSeconds() {
        return properties.getJwt().getAccessTokenMinutes() * 60;
    }
}
