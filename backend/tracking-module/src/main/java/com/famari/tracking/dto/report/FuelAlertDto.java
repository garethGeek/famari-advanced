package com.famari.tracking.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Low / critical fuel level warning.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuelAlertDto {

    private Long vehicleId;
    /** "Make Model". */
    private String vehicle;
    private String registrationNumber;
    /** "Critical fuel level: 12.5%" / "Low fuel level: 20.0%". */
    private String message;
    /** "danger" (below 15 %) or "warning" (below 25 %). */
    private String type;
    private BigDecimal levelPercent;
}
