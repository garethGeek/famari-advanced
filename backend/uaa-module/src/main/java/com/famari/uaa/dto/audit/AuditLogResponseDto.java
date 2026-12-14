package com.famari.uaa.dto.audit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponseDto {

    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private String action;
    private String details;
    private String ipAddress;
    private String userAgent;
    private String url;
    private String modelType;
    private Long modelId;
    private String oldValues;
    private String newValues;
    private LocalDateTime createdAt;
}
