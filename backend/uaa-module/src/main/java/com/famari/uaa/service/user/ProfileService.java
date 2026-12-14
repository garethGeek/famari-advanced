package com.famari.uaa.service.user;

import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.user.ChangePasswordRequestDto;
import com.famari.uaa.dto.user.ProfileUpdateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;

/**
 * The logged-in user's own account (PHP ProfileController + PasswordController).
 */
public interface ProfileService {

    UserResponseDto getProfile();

    /** Changing the email removes the verification and sends a new verification link (PHP behaviour). */
    UserResponseDto updateProfile(ProfileUpdateRequestDto request);

    /** Returns new tokens because all old tokens stop working after a password change. */
    LoginResponseDto changePassword(ChangePasswordRequestDto request);

    void deleteAccount(PasswordConfirmRequestDto request);
}
