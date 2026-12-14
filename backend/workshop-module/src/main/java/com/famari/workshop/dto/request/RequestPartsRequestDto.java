package com.famari.workshop.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Request spare parts for a maintenance request (PHP MaintenanceWorkflowController::requestParts).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestPartsRequestDto {

    @NotEmpty(message = "Select at least one spare part")
    @Size(max = 50, message = "At most 50 parts can be requested at once")
    private List<@Valid PartLineRequestDto> items;

    @Size(max = 2000, message = "Justification may not be longer than 2000 characters")
    private String justification;
}
