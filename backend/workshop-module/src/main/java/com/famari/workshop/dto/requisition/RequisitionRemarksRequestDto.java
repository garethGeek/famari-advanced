package com.famari.workshop.dto.requisition;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Remarks of a manager / head decision (optional on approve; on reject PHP defaults to "No remarks provided"). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionRemarksRequestDto {

    @Size(max = 5000, message = "Remarks must have at most 5000 characters")
    private String remarks;
}
