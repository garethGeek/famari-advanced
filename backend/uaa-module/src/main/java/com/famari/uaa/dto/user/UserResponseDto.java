package com.famari.uaa.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String name;
    private String email;
    private boolean emailVerified;
    private LocalDateTime emailVerifiedAt;
    private boolean enabled;
    private boolean locked;
    private boolean mustChangePassword;
    private LocalDateTime lastLoginAt;
    private List<RoleSummaryDto> roles;
    /** Permission names from all roles (for showing/hiding menu items later). */
    private List<String> permissions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoleSummaryDto {
        private Long id;
        private String name;
        private String displayName;
    }
}
