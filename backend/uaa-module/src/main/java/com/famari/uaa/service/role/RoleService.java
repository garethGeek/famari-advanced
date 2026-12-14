package com.famari.uaa.service.role;

import com.famari.uaa.dto.role.PermissionGroupResponseDto;
import com.famari.uaa.dto.role.RoleResponseDto;

import java.util.List;

/**
 * Read-only view of roles and the identified permissions (role editing comes with permission enforcement).
 */
public interface RoleService {

    List<RoleResponseDto> listRoles();

    RoleResponseDto getRole(Long id);

    List<PermissionGroupResponseDto> listPermissionsByModule();
}
