package com.famari.uaa.mapper.user;

import com.famari.common.dto.LookupDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.entity.role.Permission;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * User entity -> DTOs. Call inside a transaction (roles are lazy).
 */
@Component
public class UserMapper {

    /** Full user with roles and permission names. */
    public UserResponseDto toDto(User user) {
        List<Role> roles = user.getRoles().stream().sorted(Comparator.comparing(Role::getLevel).reversed()).toList();
        return UserResponseDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .emailVerified(user.isEmailVerified())
                .emailVerifiedAt(user.getEmailVerifiedAt())
                .enabled(Boolean.TRUE.equals(user.getEnabled()))
                .locked(user.isLocked())
                .mustChangePassword(Boolean.TRUE.equals(user.getMustChangePassword()))
                .lastLoginAt(user.getLastLoginAt())
                .roles(roles.stream()
                        .map(r -> new UserResponseDto.RoleSummaryDto(r.getId(), r.getName(), r.getDisplayName()))
                        .toList())
                .permissions(roles.stream()
                        .flatMap(r -> r.getPermissions().stream())
                        .map(Permission::getName)
                        .distinct()
                        .sorted()
                        .toList())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /** List rows: roles without the permission list. */
    public UserResponseDto toListDto(User user) {
        UserResponseDto dto = toDto(user);
        dto.setPermissions(null);
        return dto;
    }

    public LookupDto toLookup(User user) {
        return new LookupDto(user.getId(), user.getName(), user.getEmail());
    }
}
