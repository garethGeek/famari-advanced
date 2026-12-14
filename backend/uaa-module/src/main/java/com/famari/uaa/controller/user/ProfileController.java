package com.famari.uaa.controller.user;

import com.famari.common.constants.AppConstants;
import com.famari.common.response.Response;
import com.famari.uaa.dto.auth.LoginResponseDto;
import com.famari.uaa.dto.auth.PasswordConfirmRequestDto;
import com.famari.uaa.dto.user.ChangePasswordRequestDto;
import com.famari.uaa.dto.user.ProfileUpdateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.service.user.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The logged-in user's own profile. Any logged-in user; no permission needed.
 */
@Tag(name = "Profile")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/profile")
public class ProfileController {

    private final ProfileService profileService;

    @Operation(summary = "My profile")
    @GetMapping
    public Response<UserResponseDto> get() {
        return Response.success(profileService.getProfile());
    }

    @Operation(summary = "Update my name and email")
    @PutMapping
    public Response<UserResponseDto> update(@Valid @RequestBody ProfileUpdateRequestDto request) {
        return Response.success(profileService.updateProfile(request), "Profile updated successfully");
    }

    @Operation(summary = "Change my password (returns new tokens)")
    @PutMapping("/password")
    public Response<LoginResponseDto> changePassword(@Valid @RequestBody ChangePasswordRequestDto request) {
        return Response.success(profileService.changePassword(request), "Password updated successfully");
    }

    @Operation(summary = "Delete my account (password required)")
    @DeleteMapping
    public Response<Void> delete(@Valid @RequestBody PasswordConfirmRequestDto request) {
        profileService.deleteAccount(request);
        return Response.success("Your account has been deleted");
    }
}
