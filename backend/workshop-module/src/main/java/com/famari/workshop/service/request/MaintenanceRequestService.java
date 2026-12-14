package com.famari.workshop.service.request;

import com.famari.common.dto.LookupDto;
import com.famari.workshop.dto.request.AssignTechnicianRequestDto;
import com.famari.workshop.dto.request.CompleteWorkRequestDto;
import com.famari.workshop.dto.request.DiagnosisRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestResponseDto;
import com.famari.workshop.dto.request.MaintenanceRequestStatsDto;
import com.famari.workshop.dto.request.RequestPartsRequestDto;
import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Maintenance request workflow (PHP MaintenanceWorkflowController: index, store, show, assignTechnician,
 * updateDiagnosis, requestParts, completeWork).
 */
public interface MaintenanceRequestService {

    /** Sorting by "priority" orders urgent > high > medium > low, then newest request first (PHP default). */
    Page<MaintenanceRequestResponseDto> search(String search, MaintenanceRequestStatus status,
                                               MaintenanceRequestPriority priority,
                                               MaintenanceRequestMaintenanceType maintenanceType,
                                               Long vehicleId, Long assignedToId, Pageable pageable);

    MaintenanceRequestStatsDto stats();

    List<LookupDto> lookup(MaintenanceRequestStatus status, Long vehicleId);

    /** Employees who can be assigned: maintenance department, technicians and mechanics. */
    List<LookupDto> technicians();

    MaintenanceRequestResponseDto getById(Long id);

    MaintenanceRequestResponseDto create(MaintenanceRequestRequestDto request);

    WorkflowResult<MaintenanceRequestResponseDto> assignTechnician(Long id, AssignTechnicianRequestDto request);

    MaintenanceRequestResponseDto updateDiagnosis(Long id, DiagnosisRequestDto request);

    MaintenanceRequestResponseDto requestParts(Long id, RequestPartsRequestDto request);

    WorkflowResult<MaintenanceRequestResponseDto> complete(Long id, CompleteWorkRequestDto request);
}
