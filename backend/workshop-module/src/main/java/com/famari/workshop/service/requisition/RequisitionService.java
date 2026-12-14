package com.famari.workshop.service.requisition;

import com.famari.workshop.dto.requisition.RequisitionInventoryOptionDto;
import com.famari.workshop.dto.requisition.RequisitionRequestDto;
import com.famari.workshop.dto.requisition.RequisitionResponseDto;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Requisition lists of job cards with two-level approval (PHP RequisitionListController +
 * RequisitionList / RequisitionListItem models).
 */
public interface RequisitionService {

    Page<RequisitionResponseDto> search(String search, RequisitionListStatus status, Long jobCardId, Pageable pageable);

    /** Requisitions waiting for the manager (status MANAGER_PENDING), oldest submission first. */
    Page<RequisitionResponseDto> managerQueue(int page, int size);

    /** Requisitions waiting for the head (status HEAD_PENDING), oldest manager approval first. */
    Page<RequisitionResponseDto> headQueue(int page, int size);

    /** Active inventory items for the requisition form (PHP create/edit). */
    List<RequisitionInventoryOptionDto> inventoryOptions();

    RequisitionResponseDto getById(Long id);

    RequisitionResponseDto create(RequisitionRequestDto request);

    RequisitionResponseDto update(Long id, RequisitionRequestDto request);

    void delete(Long id);

    RequisitionResponseDto submit(Long id);

    RequisitionResponseDto approveByManager(Long id, String remarks);

    RequisitionResponseDto rejectByManager(Long id, String remarks);

    RequisitionResponseDto approveByHead(Long id, String remarks);

    RequisitionResponseDto rejectByHead(Long id, String remarks);

    RequisitionResponseDto complete(Long id);
}
