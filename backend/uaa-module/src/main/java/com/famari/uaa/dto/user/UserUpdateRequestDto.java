package com.famari.uaa.dto.user;

import com.famari.uaa.constants.SecurityConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Admin updates a user (PHP UserManagementController::update). Password is optional;
 * the role list replaces the user's roles (empty list removes all roles, as in PHP).
 */
@Getter
@Setter
@NoArgsConstructor
public class UserUpdateRequestDto {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name may not be longer than 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @Pattern(regexp = SecurityConstants.PASSWORD_REGEX, message = SecurityConstants.PASSWORD_MESSAGE)
    private String password;

    private String passwordConfirmation;

    private List<Long> roleIds = new ArrayList<>();
}
