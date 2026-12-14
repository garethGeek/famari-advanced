package com.famari.notification.dto.sms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Gateway settings. Leave password/token empty to keep the stored values.
 */
@Getter
@Setter
@NoArgsConstructor
public class SmsApiSettingsRequestDto {

    @NotBlank(message = "Base URL is required")
    @Pattern(regexp = "^https?://.+", message = "Base URL must be a valid http(s) URL")
    @Size(max = 255)
    private String baseUrl;

    @NotBlank(message = "Username is required")
    @Size(max = 100)
    private String username;

    @Size(max = 100)
    private String password;

    @Size(max = 500)
    private String token;

    @NotBlank(message = "Sender ID is required")
    @Size(max = 20, message = "Sender ID may not be longer than 20 characters")
    private String senderId;
}
