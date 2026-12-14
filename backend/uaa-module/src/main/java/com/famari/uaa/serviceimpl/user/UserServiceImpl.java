package com.famari.uaa.serviceimpl.user;

import com.famari.common.audit.AuditTrail;
import com.famari.common.constants.RoleName;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.uaa.dto.user.UserCreateRequestDto;
import com.famari.uaa.dto.user.UserResponseDto;
import com.famari.uaa.dto.user.UserUpdateRequestDto;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.mapper.user.UserMapper;
import com.famari.uaa.repository.role.RoleRepository;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.repository.user.UserTokenRepository;
import com.famari.uaa.service.mail.MailService;
import com.famari.uaa.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserTokenRepository userTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final MailService mailService;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDto> search(String search, String role, Boolean enabled, Pageable pageable) {
        Specification<User> spec = Specification.where(SpecificationUtil.<User>search(search, "name", "email"))
                .and(SpecificationUtil.isTrue("enabled", enabled));
        if (StringUtil.hasText(role)) {
            spec = spec.and((root, query, cb) -> {
                query.distinct(true);
                return cb.equal(root.join("roles").get("name"), role);
            });
        }
        return userRepository.findAll(spec, pageable).map(userMapper::toListDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup() {
        return userRepository.findAll(Sort.by("name")).stream()
                .filter(u -> Boolean.TRUE.equals(u.getEnabled()))
                .map(userMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getById(Long id) {
        return userMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public UserResponseDto create(UserCreateRequestDto request) {
        if (!request.getPassword().equals(request.getPasswordConfirmation())) {
            throw new BadRequestException("The password confirmation does not match");
        }
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setEmailVerifiedAt(LocalDateTime.now()); // auto-verify admin created accounts (PHP)
        user.setMustChangePassword(true);
        user.setRoles(resolveRoles(request.getRoleIds()));
        userRepository.save(user);

        auditTrail.log("user.created", "User", user.getId(), Map.of("user_id", user.getId(), "email", email,
                "roles", roleNames(user.getRoles())));
        mailService.sendWelcome(user.getEmail(), user.getName(), request.getPassword());
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto update(Long id, UserUpdateRequestDto request) {
        User user = find(id);
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("The email has already been taken");
        }
        Set<String> oldRoles = roleNames(user.getRoles());
        user.setName(request.getName().trim());
        user.setEmail(email);

        boolean passwordChanged = StringUtil.hasText(request.getPassword());
        if (passwordChanged) {
            if (!request.getPassword().equals(request.getPasswordConfirmation())) {
                throw new BadRequestException("The password confirmation does not match");
            }
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setPasswordChangedAt(LocalDateTime.now());
            user.setMustChangePassword(true);
            user.setTokenVersion(user.getTokenVersion() + 1);
        }

        Set<Role> newRoles = resolveRoles(request.getRoleIds());
        Set<String> newRoleNames = roleNames(newRoles);
        guardLastSuperAdmin(user, oldRoles, newRoleNames);
        user.setRoles(newRoles);
        userRepository.save(user);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("user_id", user.getId());
        details.put("email", email);
        details.put("password_changed", passwordChanged);
        auditTrail.log("user.updated", "User", user.getId(), details);
        if (!oldRoles.equals(newRoleNames)) {
            auditTrail.logChange("privilege.roles_changed", "User", user.getId(), oldRoles, newRoleNames);
        }
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (Objects.equals(id, loggedUser.getId())) {
            throw new InvalidStateException("You cannot delete your own account");
        }
        User user = find(id);
        guardLastSuperAdmin(user, roleNames(user.getRoles()), Set.of());
        auditTrail.log("user.deleted", "User", user.getId(), Map.of("user_id", user.getId(), "email", user.getEmail()));
        userTokenRepository.deleteByUserId(user.getId());
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public UserResponseDto setEnabled(Long id, boolean enabled) {
        if (Objects.equals(id, loggedUser.getId()) && !enabled) {
            throw new InvalidStateException("You cannot disable your own account");
        }
        User user = find(id);
        if (!enabled) {
            guardLastSuperAdmin(user, roleNames(user.getRoles()), Set.of());
            user.setTokenVersion(user.getTokenVersion() + 1); // end the user's sessions
        }
        user.setEnabled(enabled);
        userRepository.save(user);
        auditTrail.log(enabled ? "user.enabled" : "user.disabled", "User", user.getId(), Map.of("email", user.getEmail()));
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto unlock(Long id) {
        User user = find(id);
        user.setLockedUntil(null);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);
        auditTrail.log("user.unlocked", "User", user.getId(), Map.of("email", user.getEmail()));
        return userMapper.toDto(user);
    }

    private User find(Long id) {
        return userRepository.findWithRolesById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private Set<Role> resolveRoles(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> unique = new HashSet<>(roleIds);
        List<Role> roles = roleRepository.findAllById(unique);
        if (roles.size() != unique.size()) {
            throw new BadRequestException("One or more selected roles do not exist");
        }
        return new HashSet<>(roles);
    }

    private Set<String> roleNames(Set<Role> roles) {
        return roles.stream().map(Role::getName).collect(Collectors.toCollection(java.util.TreeSet::new));
    }

    /** Keeps at least one enabled super admin in the system. */
    private void guardLastSuperAdmin(User user, Set<String> oldRoles, Set<String> newRoles) {
        boolean losingSuperAdmin = oldRoles.contains(RoleName.SUPER_ADMIN) && !newRoles.contains(RoleName.SUPER_ADMIN);
        if (losingSuperAdmin && Boolean.TRUE.equals(user.getEnabled())
                && userRepository.countEnabledByRoleName(RoleName.SUPER_ADMIN) <= 1) {
            throw new InvalidStateException("At least one active super administrator must remain");
        }
    }
}
