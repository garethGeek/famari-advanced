package com.famari.uaa.entity.role;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "permissions", e.g. "fleet.create". Permissions are identified and assigned to roles,
 * and loaded into the security context, but no endpoint checks them yet.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    /** module.action, e.g. "workshop.approve". */
    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "display_name", length = 255)
    private String displayName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** The part before the dot, e.g. "workshop". */
    @Column(name = "module", nullable = false, length = 100)
    private String module;

    /** The part after the dot, e.g. "approve". */
    @Column(name = "action", nullable = false, length = 100)
    private String action;
}
