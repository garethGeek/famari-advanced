package com.famari.uaa.dto.user;

import com.famari.uaa.constants.SecurityConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChangePasswordRequestDto {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Pattern(regexp = SecurityConstants.PASSWORD_REGEX, message = SecurityConstants.PASSWORD_MESSAGE)
    private String password;

    @NotBlank(message = "Password confirmation is required")
    private String passwordConfirmation;
}
