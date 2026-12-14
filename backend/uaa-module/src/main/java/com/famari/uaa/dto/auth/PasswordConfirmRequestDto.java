package com.famari.uaa.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Current password, asked again before sensitive actions (PHP confirm-password, delete account).
 */
@Getter
@Setter
@NoArgsConstructor
public class PasswordConfirmRequestDto {

    @NotBlank(message = "Password is required")
    private String password;
}
