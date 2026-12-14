package com.famari.uaa.mapper.role;

import com.famari.uaa.dto.role.PermissionResponseDto;
import com.famari.uaa.dto.role.RoleResponseDto;
import com.famari.uaa.entity.role.Permission;
import com.famari.uaa.entity.role.Role;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public RoleResponseDto toDto(Role role, long userCount) {
        return RoleResponseDto.builder()
                .id(role.getId())
                .name(role.getName())
                .displayName(role.getDisplayName())
                .description(role.getDescription())
                .level(role.getLevel())
                .userCount(userCount)
                .permissions(role.getPermissions().stream().map(Permission::getName).sorted().toList())
                .build();
    }

    public PermissionResponseDto toDto(Permission permission) {
        return PermissionResponseDto.builder()
                .id(permission.getId())
                .name(permission.getName())
                .displayName(permission.getDisplayName())
                .description(permission.getDescription())
                .module(permission.getModule())
                .action(permission.getAction())
                .build();
    }
}
