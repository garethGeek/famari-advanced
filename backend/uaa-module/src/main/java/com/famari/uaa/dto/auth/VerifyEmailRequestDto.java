package com.famari.uaa.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VerifyEmailRequestDto {

    @NotBlank(message = "Verification token is required")
    private String token;
}
