package com.famari.uaa.serviceimpl.auth;

import com.famari.common.audit.AuditTrail;
import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.ResponseMessage;
import com.famari.common.constants.RoleName;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ForbiddenException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.UnauthorizedException;
import com.famari.common.security.LoggedUser;
import com.famari.uaa.config.SecurityProperties;
import com.famari.uaa.constants.SecurityConstants;
import com.famari.uaa.dto.auth.ForgotPasswordRequestDto;
import com.famari.uaa.dto.auth.LoginRequestDto;
import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.auth.RefreshTokenRequestDto;
import com.famari.uaa.dto.auth.RegisterRequestDto;
import com.famari.uaa.dto.auth.ResetPasswordRequestDto;
import com.famari.uaa.dto.auth.VerifyEmailRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.enums.user.UserTokenType;
import com.famari.uaa.mapper.user.UserMapper;
import com.famari.uaa.repository.role.RoleRepository;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.security.JwtService;
import com.famari.uaa.security.TokenIssuer;
import com.famari.uaa.service.auth.AuthService;
import com.famari.uaa.service.mail.MailService;
import com.famari.uaa.service.user.UserTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String GENERIC_RESET_MESSAGE = "If the email exists, a password reset link has been sent";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenIssuer tokenIssuer;
    private final UserMapper userMapper;
    private final UserTokenService userTokenService;
    private final MailService mailService;
    private final SecurityProperties securityProperties;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    /**
     * Failed attempts must be saved even though an exception is thrown, hence noRollbackFor.
     */
    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public LoginResponseDto login(LoginRequestDto request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findWithRolesByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            auditTrail.log("auth.login_failed", Map.of("email", email, "reason", "unknown email"));
            throw new UnauthorizedException(ResponseMessage.BAD_CREDENTIALS);
        }
        if (user.isLocked()) {
            long minutes = Math.max(1, Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes() + 1);
            throw new UnauthorizedException("Too many login attempts. Please try again in " + minutes + " minute(s)");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UnauthorizedException("This account is disabled. Contact the administrator", ResponseCode.ACCOUNT_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            if (attempts >= securityProperties.getMaxFailedAttempts()) {
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(LocalDateTime.now().plusMinutes(securityProperties.getLockMinutes()));
                auditTrail.log("auth.account_locked", "User", user.getId(), Map.of("email", email));
            } else {
                user.setFailedLoginAttempts(attempts);
            }
            userRepository.save(user);
            auditTrail.log("auth.login_failed", "User", user.getId(), Map.of("email", email, "reason", "wrong password"));
            throw new UnauthorizedException(ResponseMessage.BAD_CREDENTIALS);
        }
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        auditTrail.log("auth.login", "User", user.getId(), Map.of("email", email));
        return tokenIssuer.issue(user);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDto refresh(RefreshTokenRequestDto request) {
        Claims claims;
        try {
            claims = jwtService.parse(request.getRefreshToken());
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid or expired refresh token", ResponseCode.INVALID_TOKEN);
        }
        if (!SecurityConstants.TYPE_REFRESH.equals(claims.get(SecurityConstants.CLAIM_TYPE, String.class))) {
            throw new UnauthorizedException("Invalid token type", ResponseCode.INVALID_TOKEN);
        }
        User user = userRepository.findWithRolesById(Long.valueOf(claims.getSubject()))
                .orElseThrow(() -> new UnauthorizedException("User no longer exists", ResponseCode.INVALID_TOKEN));
        Integer version = claims.get(SecurityConstants.CLAIM_VERSION, Integer.class);
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UnauthorizedException("This account is disabled", ResponseCode.ACCOUNT_DISABLED);
        }
        if (version == null || !version.equals(user.getTokenVersion())) {
            throw new UnauthorizedException("Session has ended. Please log in again", ResponseCode.INVALID_TOKEN);
        }
        return tokenIssuer.issue(user);
    }

    @Override
    @Transactional
    public void logout() {
        User user = currentUser();
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        auditTrail.log("auth.logout", "User", user.getId(), null);
    }

    @Override
    @Transactional
    public LoginResponseDto register(RegisterRequestDto request) {
        if (!securityProperties.isAllowRegistration()) {
            throw new ForbiddenException("Self registration is disabled. Ask an administrator to create your account");
        }
        checkConfirmation(request.getPassword(), request.getPasswordConfirmation());
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setLastLoginAt(LocalDateTime.now());
        roleRepository.findByName(RoleName.DEFAULT_ROLE).ifPresent(role -> user.getRoles().add(role));
        userRepository.save(user);

        String token = userTokenService.create(user, UserTokenType.EMAIL_VERIFICATION, securityProperties.getEmailVerificationMinutes());
        mailService.sendEmailVerification(user.getEmail(), user.getName(), token);
        auditTrail.log("user.self_registered", "User", user.getId(), Map.of("email", email));
        // PHP logs the new user in straight away
        return tokenIssuer.issue(user);
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequestDto request) {
        userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .filter(u -> Boolean.TRUE.equals(u.getEnabled()))
                .ifPresent(user -> {
                    String token = userTokenService.create(user, UserTokenType.PASSWORD_RESET, securityProperties.getPasswordResetMinutes());
                    mailService.sendPasswordReset(user.getEmail(), user.getName(), token);
                    auditTrail.log("auth.password_reset_requested", "User", user.getId(), null);
                });
        // Same answer whether or not the email exists, so accounts cannot be discovered
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDto request) {
        checkConfirmation(request.getPassword(), request.getPasswordConfirmation());
        User user = userTokenService.consume(request.getToken(), UserTokenType.PASSWORD_RESET);
        if (!user.getEmail().equalsIgnoreCase(request.getEmail().trim())) {
            throw new BadRequestException("This password reset link is invalid or has expired");
        }
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(false);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        auditTrail.log("auth.password_reset", "User", user.getId(), null);
    }

    @Override
    @Transactional
    public UserResponseDto verifyEmail(VerifyEmailRequestDto request) {
        User user = userTokenService.consume(request.getToken(), UserTokenType.EMAIL_VERIFICATION);
        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(LocalDateTime.now());
            userRepository.save(user);
            auditTrail.log("auth.email_verified", "User", user.getId(), null);
        }
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void resendVerification() {
        User user = currentUser();
        if (user.isEmailVerified()) {
            throw new InvalidStateException("Your email address is already verified");
        }
        String token = userTokenService.create(user, UserTokenType.EMAIL_VERIFICATION, securityProperties.getEmailVerificationMinutes());
        mailService.sendEmailVerification(user.getEmail(), user.getName(), token);
    }

    @Override
    @Transactional(readOnly = true)
    public void confirmPassword(PasswordConfirmRequestDto request) {
        User user = currentUser();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("The provided password is incorrect");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto me() {
        return userMapper.toDto(currentUser());
    }

    private User currentUser() {
        Long id = loggedUser.require().id();
        return userRepository.findWithRolesById(id)
                .orElseThrow(() -> new UnauthorizedException("User no longer exists", ResponseCode.INVALID_TOKEN));
    }

    private void checkConfirmation(String password, String confirmation) {
        if (!password.equals(confirmation)) {
            throw new BadRequestException("The password confirmation does not match");
        }
    }
}
