package com.famari.workshop.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Technician diagnosis (PHP MaintenanceWorkflowController::updateDiagnosis).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiagnosisRequestDto {

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 10000, message = "Diagnosis may not be longer than 10000 characters")
    private String diagnosis;

    @DecimalMin(value = "0", message = "Estimated cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Estimated cost may have at most 8 digits and 2 decimals")
    private BigDecimal estimatedCost;

    @DecimalMin(value = "0", message = "Actual hours may not be negative")
    @DecimalMax(value = "999999.99", message = "Actual hours is too large")
    private BigDecimal actualHours;
}
