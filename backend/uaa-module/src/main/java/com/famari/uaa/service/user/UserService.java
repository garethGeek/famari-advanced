package com.famari.uaa.service.user;

import com.famari.common.dto.LookupDto;
import com.famari.uaa.dto.user.UserCreateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.dto.user.UserUpdateRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * User administration (PHP UserManagementController).
 */
public interface UserService {

    Page<UserResponseDto> search(String search, String role, Boolean enabled, Pageable pageable);

    List<LookupDto> lookup();

    UserResponseDto getById(Long id);

    /** Admin-created users are auto-verified, get a welcome email and must change the password at first login. */
    UserResponseDto create(UserCreateRequestDto request);

    UserResponseDto update(Long id, UserUpdateRequestDto request);

    /** You cannot delete yourself or the last super admin. */
    void delete(Long id);

    UserResponseDto setEnabled(Long id, boolean enabled);

    /** Clears a login lockout. */
    UserResponseDto unlock(Long id);
}
