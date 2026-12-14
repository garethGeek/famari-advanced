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
 * Admin creates a user (PHP UserManagementController::store).
 */
@Getter
@Setter
@NoArgsConstructor
public class UserCreateRequestDto {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name may not be longer than 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = SecurityConstants.PASSWORD_REGEX, message = SecurityConstants.PASSWORD_MESSAGE)
    private String password;

    @NotBlank(message = "Password confirmation is required")
    private String passwordConfirmation;

    /** roles.id values. */
    private List<Long> roleIds = new ArrayList<>();
}
