package com.famari.tracking.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Best vehicle for one measure (most efficient, most trips, longest distance).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopPerformerDto {

    private Long vehicleId;
    /** "Make Model". */
    private String vehicle;
    private String registrationNumber;
    /** km/L, number of trips or km depending on the measure. */
    private BigDecimal value;
}
