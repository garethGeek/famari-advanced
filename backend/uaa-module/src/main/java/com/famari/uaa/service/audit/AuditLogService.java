package com.famari.uaa.service.audit;

import com.famari.uaa.dto.audit.AuditLogResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AuditLogService {

    Page<AuditLogResponseDto> search(String search, Long userId, String action, LocalDate from, LocalDate to, Pageable pageable);

    AuditLogResponseDto getById(Long id);
}
