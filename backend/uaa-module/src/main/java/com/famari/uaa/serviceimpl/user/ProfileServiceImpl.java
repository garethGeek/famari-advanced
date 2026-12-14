package com.famari.uaa.serviceimpl.user;

import com.famari.common.audit.AuditTrail;
import com.famari.common.constants.ResponseCode;
import com.famari.common.constants.RoleName;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.UnauthorizedException;
import com.famari.common.security.LoggedUser;
import com.famari.uaa.config.SecurityProperties;
import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.user.ChangePasswordRequestDto;
import com.famari.uaa.dto.user.ProfileUpdateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.enums.user.UserTokenType;
import com.famari.uaa.mapper.user.UserMapper;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.repository.user.UserTokenRepository;
import com.famari.uaa.security.TokenIssuer;
import com.famari.uaa.service.mail.MailService;
import com.famari.uaa.service.user.ProfileService;
import com.famari.uaa.service.user.UserTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final UserTokenRepository userTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final TokenIssuer tokenIssuer;
    private final UserTokenService userTokenService;
    private final MailService mailService;
    private final SecurityProperties securityProperties;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getProfile() {
        return userMapper.toDto(currentUser());
    }

    @Override
    @Transactional
    public UserResponseDto updateProfile(ProfileUpdateRequestDto request) {
        User user = currentUser();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        boolean emailChanged = !email.equalsIgnoreCase(user.getEmail());
        user.setName(request.getName().trim());
        user.setEmail(email);
        if (emailChanged) {
            user.setEmailVerifiedAt(null);
        }
        userRepository.save(user);
        if (emailChanged) {
            String token = userTokenService.create(user, UserTokenType.EMAIL_VERIFICATION, securityProperties.getEmailVerificationMinutes());
            mailService.sendEmailVerification(user.getEmail(), user.getName(), token);
        }
        auditTrail.log("profile.updated", "User", user.getId(), Map.of("emailChanged", emailChanged));
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public LoginResponseDto changePassword(ChangePasswordRequestDto request) {
        User user = currentUser();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("The current password is incorrect");
        }
        if (!request.getPassword().equals(request.getPasswordConfirmation())) {
            throw new BadRequestException("The password confirmation does not match");
        }
        if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("The new password must be different from the current password");
        }
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(false);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        auditTrail.log("profile.password_changed", "User", user.getId(), null);
        return tokenIssuer.issue(user);
    }

    @Override
    @Transactional
    public void deleteAccount(PasswordConfirmRequestDto request) {
        User user = currentUser();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("The provided password is incorrect");
        }
        boolean isSuperAdmin = user.getRoles().stream().anyMatch(r -> RoleName.SUPER_ADMIN.equals(r.getName()));
        if (isSuperAdmin && userRepository.countEnabledByRoleName(RoleName.SUPER_ADMIN) <= 1) {
            throw new InvalidStateException("You are the last super administrator and cannot delete your account");
        }
        auditTrail.log("profile.deleted", "User", user.getId(), Map.of("email", user.getEmail()));
        userTokenRepository.deleteByUserId(user.getId());
        userRepository.delete(user);
    }

    private User currentUser() {
        Long id = loggedUser.require().id();
        return userRepository.findWithRolesById(id)
                .orElseThrow(() -> new UnauthorizedException("User no longer exists", ResponseCode.INVALID_TOKEN));
    }
}
