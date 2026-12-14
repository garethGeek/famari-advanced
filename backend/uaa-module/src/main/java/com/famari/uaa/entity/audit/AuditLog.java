package com.famari.uaa.entity.audit;

import com.famari.common.entity.BaseEntity;
import com.famari.uaa.entity.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "audit_logs": who did what, when and from where.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "audit_logs_user_id_foreign", columnList = "user_id"),
        @Index(name = "audit_logs_action_index", columnList = "action"),
        @Index(name = "audit_logs_created_at_index", columnList = "created_at")
})
public class AuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "action", length = 255)
    private String action;

    /** JSON text. */
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "url", length = 500)
    private String url;

    @Column(name = "model_type", length = 255)
    private String modelType;

    @Column(name = "model_id")
    private Long modelId;

    /** JSON text. */
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues;

    /** JSON text. */
    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues;
}
