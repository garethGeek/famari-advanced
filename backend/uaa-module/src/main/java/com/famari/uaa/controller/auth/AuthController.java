package com.famari.uaa.controller.auth;

import com.famari.common.constants.AppConstants;
import com.famari.common.response.Response;
import com.famari.uaa.dto.auth.ForgotPasswordRequestDto;
import com.famari.uaa.dto.auth.LoginRequestDto;
import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.auth.RefreshTokenRequestDto;
import com.famari.uaa.dto.auth.RegisterRequestDto;
import com.famari.uaa.dto.auth.ResetPasswordRequestDto;
import com.famari.uaa.dto.auth.VerifyEmailRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.service.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication. login/refresh/register/forgot-password/reset-password/verify-email are public;
 * the rest need a token. No permission is needed for any of these.
 */
@Tag(name = "Auth")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Log in with email and password")
    @PostMapping("/login")
    public Response<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return Response.success(authService.login(request), "Login successful");
    }

    @Operation(summary = "Get a new access token with a refresh token")
    @PostMapping("/refresh")
    public Response<LoginResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        return Response.success(authService.refresh(request));
    }

    @Operation(summary = "Log out (ends all sessions of the current user)")
    @PostMapping("/logout")
    public Response<Void> logout() {
        authService.logout();
        return Response.success("Logged out successfully");
    }

    @Operation(summary = "Self registration (default role operations_user, email verification required)")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Response<LoginResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        return Response.success(authService.register(request), "Registration successful. Please verify your email address");
    }

    @Operation(summary = "Email a password reset link")
    @PostMapping("/forgot-password")
    public Response<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        authService.forgotPassword(request);
        return Response.success("If the email exists, a password reset link has been sent");
    }

    @Operation(summary = "Set a new password with the emailed token")
    @PostMapping("/reset-password")
    public Response<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDto request) {
        authService.resetPassword(request);
        return Response.success("Your password has been reset. You can now log in");
    }

    @Operation(summary = "Verify the email address with the emailed token")
    @PostMapping("/verify-email")
    public Response<UserResponseDto> verifyEmail(@Valid @RequestBody VerifyEmailRequestDto request) {
        return Response.success(authService.verifyEmail(request), "Email verified successfully");
    }

    @Operation(summary = "Send the verification email again")
    @PostMapping("/verification-notification")
    public Response<Void> resendVerification() {
        authService.resendVerification();
        return Response.success("A new verification link has been sent to your email address");
    }

    @Operation(summary = "Check the current user's password before a sensitive action")
    @PostMapping("/confirm-password")
    public Response<Void> confirmPassword(@Valid @RequestBody PasswordConfirmRequestDto request) {
        authService.confirmPassword(request);
        return Response.success("Password confirmed");
    }

    @Operation(summary = "The logged-in user with roles and permissions")
    @GetMapping("/me")
    public Response<UserResponseDto> me() {
        return Response.success(authService.me());
    }
}
