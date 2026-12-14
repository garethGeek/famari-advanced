package com.famari.notification.entity.sms;

import com.famari.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Single-row table holding the SMS gateway settings, notification switches and templates.
 * (PHP kept these in .env and config/sms.php and rewrote those files from the settings page.)
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "sms_settings")
public class SmsSetting extends BaseEntity {

    @Column(name = "base_url", nullable = false, length = 255)
    private String baseUrl;

    @Column(name = "username", length = 100)
    private String username;

    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "token", length = 500)
    private String token;

    @Column(name = "sender_id", nullable = false, length = 20)
    private String senderId;

    @Column(name = "maintenance_assignment_enabled", nullable = false)
    private Boolean maintenanceAssignmentEnabled = true;

    @Column(name = "parts_approval_enabled", nullable = false)
    private Boolean partsApprovalEnabled = true;

    @Column(name = "parts_shortage_enabled", nullable = false)
    private Boolean partsShortageEnabled = true;

    @Column(name = "maintenance_completion_enabled", nullable = false)
    private Boolean maintenanceCompletionEnabled = true;

    @Column(name = "trip_assignment_enabled", nullable = false)
    private Boolean tripAssignmentEnabled = true;

    @Column(name = "trip_update_enabled", nullable = false)
    private Boolean tripUpdateEnabled = true;

    @Column(name = "trip_completion_enabled", nullable = false)
    private Boolean tripCompletionEnabled = true;

    @Column(name = "maintenance_assignment_template", nullable = false, columnDefinition = "TEXT")
    private String maintenanceAssignmentTemplate;

    @Column(name = "parts_approval_template", nullable = false, columnDefinition = "TEXT")
    private String partsApprovalTemplate;

    @Column(name = "parts_shortage_template", nullable = false, columnDefinition = "TEXT")
    private String partsShortageTemplate;

    @Column(name = "maintenance_completion_template", nullable = false, columnDefinition = "TEXT")
    private String maintenanceCompletionTemplate;

    @Column(name = "trip_assignment_template", nullable = false, columnDefinition = "TEXT")
    private String tripAssignmentTemplate;

    @Column(name = "trip_update_template", nullable = false, columnDefinition = "TEXT")
    private String tripUpdateTemplate;

    @Column(name = "trip_completion_template", nullable = false, columnDefinition = "TEXT")
    private String tripCompletionTemplate;
}
