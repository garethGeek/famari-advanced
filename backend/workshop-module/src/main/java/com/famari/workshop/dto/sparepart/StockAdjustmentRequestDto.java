package com.famari.workshop.dto.sparepart;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * "Update Stock" modal of the PHP parts list (its form posted to "#": the action was never written).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustmentRequestDto {

    /** Positive to add units, negative to remove them; not zero. */
    @NotNull(message = "Stock change is required")
    private Integer stockChange;

    @NotBlank(message = "Reason is required")
    @Pattern(regexp = "purchase|used|damaged|returned|adjustment",
            message = "Reason must be one of purchase, used, damaged, returned, adjustment")
    private String reason;

    @Size(max = 2000, message = "Notes may not be longer than 2000 characters")
    private String notes;
}
