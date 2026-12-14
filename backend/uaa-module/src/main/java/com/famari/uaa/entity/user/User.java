package com.famari.uaa.entity.user;

import com.famari.common.entity.BaseEntity;
import com.famari.uaa.entity.role.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Table "users". Same columns as PHP (name, email, email_verified_at, password) plus
 * security columns used by the Java version: enabled, lockout, last login, token version.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    /** BCrypt hash. */
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /** Disabled users cannot log in and their tokens stop working. */
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    /** Set for accounts created by an admin; the user must change the password after first login. */
    @Column(name = "must_change_password", nullable = false)
    private Boolean mustChangePassword = false;

    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;

    /** Login is refused until this time after too many failed attempts. */
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    /**
     * Copied into every JWT. Increasing it (logout, password change, disable) makes all
     * tokens issued before unusable.
     */
    @Column(name = "token_version", nullable = false)
    private Integer tokenVersion = 0;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_user",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public boolean isLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }
}
