package com.famari.uaa.seeder;

import com.famari.common.constants.RoleName;
import com.famari.common.util.StringUtil;
import com.famari.uaa.config.AppProperties;
import com.famari.uaa.constants.PermissionCatalog;
import com.famari.uaa.entity.role.Permission;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.repository.role.PermissionRepository;
import com.famari.uaa.repository.role.RoleRepository;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.util.TokenUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Seeds roles, permissions and the first super admin on startup (PHP RolePermissionSeeder + DatabaseSeeder admin).
 * - Missing permissions are created; super_admin always gets every permission.
 * - A role gets its default permissions only when it is first created (so later changes are kept).
 * - The first admin is created only when the users table is empty.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class UaaDataSeeder implements ApplicationRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Permission> permissions = seedPermissions();
        seedRoles(permissions);
        seedAdmin();
    }

    private Map<String, Permission> seedPermissions() {
        Map<String, Permission> existing = permissionRepository.findAll().stream()
                .collect(Collectors.toMap(Permission::getName, Function.identity()));
        PermissionCatalog.MODULE_ACTIONS.forEach((module, actions) -> actions.forEach(action -> {
            String name = module + "." + action;
            if (!existing.containsKey(name)) {
                Permission p = new Permission();
                p.setName(name);
                p.setModule(module);
                p.setAction(action);
                p.setDisplayName(PermissionCatalog.displayName(module, action));
                p.setDescription(PermissionCatalog.displayName(action, module).split(" - ")[0] + " access for " + module + " module.");
                existing.put(name, permissionRepository.save(p));
            }
        }));
        return existing;
    }

    private void seedRoles(Map<String, Permission> permissions) {
        for (PermissionCatalog.RoleDefinition def : PermissionCatalog.ROLES) {
            Role role = roleRepository.findByName(def.name()).orElse(null);
            boolean created = role == null;
            if (created) {
                role = new Role();
                role.setName(def.name());
                role.setDisplayName(def.displayName());
                role.setDescription(def.description());
                role.setLevel(def.level());
            }
            if (created || RoleName.SUPER_ADMIN.equals(def.name())) {
                Set<Permission> assigned = new HashSet<>(role.getPermissions());
                PermissionCatalog.permissionsFor(def.name()).forEach(n -> assigned.add(permissions.get(n)));
                role.setPermissions(assigned);
            }
            roleRepository.save(role);
        }
    }

    private void seedAdmin() {
        if (userRepository.count() > 0) {
            return;
        }
        AppProperties.Admin cfg = appProperties.getSeed().getAdmin();
        String password = cfg.getPassword();
        boolean generated = StringUtil.isBlank(password);
        if (generated) {
            password = TokenUtil.randomPassword(16);
        }
        User admin = new User();
        admin.setName(cfg.getName());
        admin.setEmail(cfg.getEmail().toLowerCase());
        admin.setPassword(passwordEncoder.encode(password));
        admin.setEmailVerifiedAt(LocalDateTime.now());
        admin.setPasswordChangedAt(LocalDateTime.now());
        admin.setMustChangePassword(true);
        admin.setRoles(new HashSet<>(roleRepository.findByNameIn(List.of(RoleName.SUPER_ADMIN))));
        userRepository.save(admin);
        if (generated) {
            log.warn("Created first super admin {} with generated password: {} (change it after the first login)",
                    admin.getEmail(), password);
        } else {
            log.info("Created first super admin {} (password from app.seed.admin.password; must be changed after first login)",
                    admin.getEmail());
        }
    }
}
