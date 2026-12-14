package com.famari.workshop.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Optional notes when approving or rejecting a spare part request (stored in approval_notes).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartRequestDecisionDto {

    @Size(max = 2000, message = "Notes may not be longer than 2000 characters")
    private String notes;
}
