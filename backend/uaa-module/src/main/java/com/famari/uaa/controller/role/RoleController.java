package com.famari.uaa.controller.role;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.response.ListResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.uaa.dto.role.PermissionGroupResponseDto;
import com.famari.uaa.dto.role.RoleResponseDto;
import com.famari.uaa.service.role.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Roles and the identified permissions (read-only).
 */
@Tag(name = "Roles and permissions")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1)
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "All roles with their permissions")
    @GetMapping("/roles")
    public ListResponse<RoleResponseDto> roles() {
        return ListResponse.success(roleService.listRoles());
    }

    @Operation(summary = "One role")
    @RequiredPermission(PermissionCode.ADMIN_USERS_MANAGE_ROLES)
    @GetMapping("/roles/{id}")
    public Response<RoleResponseDto> role(@PathVariable Long id) {
        return Response.success(roleService.getRole(id));
    }

    @Operation(summary = "All permissions grouped by module")
    @RequiredPermission(PermissionCode.ADMIN_USERS_MANAGE_ROLES)
    @GetMapping("/permissions")
    public ListResponse<PermissionGroupResponseDto> permissions() {
        return ListResponse.success(roleService.listPermissionsByModule());
    }
}
