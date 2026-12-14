package com.famari.workshop.dto.jobcard;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Put a job card on hold (PHP JobCardController@markAsOnHold, optional reason). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardHoldRequestDto {

    @Size(max = 2000, message = "Reason must have at most 2000 characters")
    private String reason;
}
