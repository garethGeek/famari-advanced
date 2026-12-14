package com.famari.finance.dto.related;

import com.famari.trip.enums.trip.TripStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Trip linked to an income, revenue or invoice.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripSummaryDto {

    private Long id;
    /** "Trip #12 - Dar es Salaam → Arusha" (trips have no trip number column). */
    private String label;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private TripStatus status;
}
