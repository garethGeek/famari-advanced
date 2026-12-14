package com.famari.uaa.serviceimpl.user;

import com.famari.common.exception.BadRequestException;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.entity.user.UserToken;
import com.famari.uaa.enums.user.UserTokenType;
import com.famari.uaa.repository.user.UserTokenRepository;
import com.famari.uaa.service.user.UserTokenService;
import com.famari.uaa.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserTokenServiceImpl implements UserTokenService {

    private final UserTokenRepository userTokenRepository;

    @Override
    @Transactional
    public String create(User user, UserTokenType type, int validMinutes) {
        userTokenRepository.invalidateActive(user.getId(), type, LocalDateTime.now());
        String raw = TokenUtil.newToken();
        UserToken token = new UserToken();
        token.setUser(user);
        token.setType(type);
        token.setTokenHash(TokenUtil.sha256(raw));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(validMinutes));
        userTokenRepository.save(token);
        return raw;
    }

    @Override
    @Transactional
    public User consume(String rawToken, UserTokenType type) {
        UserToken token = userTokenRepository.findByTokenHashAndType(TokenUtil.sha256(rawToken), type)
                .filter(UserToken::isUsable)
                .orElseThrow(() -> new BadRequestException(type == UserTokenType.PASSWORD_RESET
                        ? "This password reset link is invalid or has expired"
                        : "This verification link is invalid or has expired"));
        token.setUsedAt(LocalDateTime.now());
        return token.getUser();
    }
}
