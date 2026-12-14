package com.famari.uaa.serviceimpl.audit;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.RequestUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.uaa.dto.audit.AuditLogResponseDto;
import com.famari.uaa.entity.audit.AuditLog;
import com.famari.uaa.mapper.audit.AuditLogMapper;
import com.famari.uaa.repository.audit.AuditLogRepository;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.service.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Audit trail writer (implements the common AuditTrail interface for all modules) and reader.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService, AuditTrail {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final AuditLogMapper auditLogMapper;
    private final LoggedUser loggedUser;

    @Override
    @Transactional
    public void log(String action, Object details) {
        write(action, null, null, details, null, null);
    }

    @Override
    @Transactional
    public void log(String action, String modelType, Long modelId, Object details) {
        write(action, modelType, modelId, details, null, null);
    }

    @Override
    @Transactional
    public void logChange(String action, String modelType, Long modelId, Object oldValues, Object newValues) {
        write(action, modelType, modelId, null, oldValues, newValues);
    }

    private void write(String action, String modelType, Long modelId, Object details, Object oldValues, Object newValues) {
        try {
            AuditLog entry = new AuditLog();
            Long userId = loggedUser.getId();
            if (userId != null) {
                entry.setUser(userRepository.getReferenceById(userId));
            }
            entry.setAction(action);
            entry.setDetails(details instanceof String s ? s : JsonUtil.toJson(details));
            entry.setModelType(modelType);
            entry.setModelId(modelId);
            entry.setOldValues(JsonUtil.toJson(oldValues));
            entry.setNewValues(JsonUtil.toJson(newValues));
            entry.setIpAddress(RequestUtil.clientIp());
            entry.setUserAgent(RequestUtil.userAgent());
            entry.setUrl(RequestUtil.url());
            auditLogRepository.save(entry);
        } catch (RuntimeException ex) {
            // Same as PHP AuditService: never break the business action because of the audit row
            log.error("Audit log error for action {}: {}", action, ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponseDto> search(String search, Long userId, String action, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<AuditLog> spec = Specification.where(SpecificationUtil.<AuditLog>search(search, "action", "details", "ipAddress", "user.name", "user.email"))
                .and(SpecificationUtil.equal("user.id", userId))
                .and(SpecificationUtil.equal("action", action))
                .and(SpecificationUtil.dateTimeBetween("createdAt", from, to));
        return auditLogRepository.findAll(spec, pageable).map(auditLogMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponseDto getById(Long id) {
        return auditLogRepository.findById(id)
                .map(auditLogMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Audit log", id));
    }
}
