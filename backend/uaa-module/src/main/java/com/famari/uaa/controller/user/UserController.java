package com.famari.uaa.controller.user;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.constants.ResponseMessage;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.response.PageResponse;
import com.famari.common.response.Response;
import com.famari.common.security.RequiredPermission;
import com.famari.common.util.PageUtil;
import com.famari.uaa.dto.user.UserCreateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.dto.user.UserUpdateRequestDto;
import com.famari.uaa.service.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * User management (PHP admin/users).
 */
@Tag(name = "Users")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/users")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Search users (paged)")
    @RequiredPermission(PermissionCode.ADMIN_USERS_VIEW)
    @GetMapping
    public PageResponse<UserResponseDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return PageResponse.success(userService.search(search, role, enabled, PageUtil.of(page, size, sortBy, direction)));
    }

    @Operation(summary = "Active users for dropdowns")
    @GetMapping("/lookup")
    public ListResponse<LookupDto> lookup() {
        return ListResponse.success(userService.lookup());
    }

    @Operation(summary = "One user with roles and permissions")
    @RequiredPermission(PermissionCode.ADMIN_USERS_VIEW)
    @GetMapping("/{id}")
    public Response<UserResponseDto> get(@PathVariable Long id) {
        return Response.success(userService.getById(id));
    }

    @Operation(summary = "Create a user")
    @RequiredPermission(PermissionCode.ADMIN_USERS_CREATE)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<UserResponseDto> create(@Valid @RequestBody UserCreateRequestDto request) {
        return Response.success(userService.create(request), "User created successfully and welcome email sent");
    }

    @Operation(summary = "Update a user (roles are replaced)")
    @RequiredPermission({PermissionCode.ADMIN_USERS_EDIT, PermissionCode.ADMIN_USERS_MANAGE_ROLES})
    @PutMapping("/{id}")
    public Response<UserResponseDto> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequestDto request) {
        return Response.success(userService.update(id, request), "User updated successfully");
    }

    @Operation(summary = "Delete a user")
    @RequiredPermission(PermissionCode.ADMIN_USERS_DELETE)
    @DeleteMapping("/{id}")
    public Response<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Response.success(ResponseMessage.DELETED);
    }

    @Operation(summary = "Enable a user")
    @RequiredPermission(PermissionCode.ADMIN_USERS_EDIT)
    @PatchMapping("/{id}/enable")
    public Response<UserResponseDto> enable(@PathVariable Long id) {
        return Response.success(userService.setEnabled(id, true), "User enabled");
    }

    @Operation(summary = "Disable a user (ends their sessions)")
    @RequiredPermission(PermissionCode.ADMIN_USERS_EDIT)
    @PatchMapping("/{id}/disable")
    public Response<UserResponseDto> disable(@PathVariable Long id) {
        return Response.success(userService.setEnabled(id, false), "User disabled");
    }

    @Operation(summary = "Remove a login lockout")
    @RequiredPermission(PermissionCode.ADMIN_USERS_EDIT)
    @PatchMapping("/{id}/unlock")
    public Response<UserResponseDto> unlock(@PathVariable Long id) {
        return Response.success(userService.unlock(id), "User unlocked");
    }
}
