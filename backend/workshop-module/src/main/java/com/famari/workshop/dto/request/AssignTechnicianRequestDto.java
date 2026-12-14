package com.famari.workshop.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * PHP MaintenanceWorkflowController::assignTechnician (technician_id -> employees).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignTechnicianRequestDto {

    @NotNull(message = "Technician is required")
    private Long technicianId;
}
