package com.famari.uaa.service.auth;

import com.famari.uaa.dto.auth.ForgotPasswordRequestDto;
import com.famari.uaa.dto.auth.LoginRequestDto;
import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.auth.RefreshTokenRequestDto;
import com.famari.uaa.dto.auth.RegisterRequestDto;
import com.famari.uaa.dto.auth.ResetPasswordRequestDto;
import com.famari.uaa.dto.auth.VerifyEmailRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;

/**
 * Login, tokens, registration, password reset and email verification
 * (PHP Breeze controllers under app/Http/Controllers/Auth).
 */
public interface AuthService {

    LoginResponseDto login(LoginRequestDto request);

    LoginResponseDto refresh(RefreshTokenRequestDto request);

    /** Ends every session of the current user (all their tokens stop working). */
    void logout();

    LoginResponseDto register(RegisterRequestDto request);

    void forgotPassword(ForgotPasswordRequestDto request);

    void resetPassword(ResetPasswordRequestDto request);

    UserResponseDto verifyEmail(VerifyEmailRequestDto request);

    void resendVerification();

    /** Checks the current user's password (PHP confirm-password). */
    void confirmPassword(PasswordConfirmRequestDto request);

    UserResponseDto me();
}
