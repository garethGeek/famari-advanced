package com.famari.fleet.dto.driver;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Trip history row on the driver detail page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverTripDto {

    private Long id;
    private String origin;
    private String destination;
    /** TripStatus value (SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED). */
    private String status;
    private LocalDateTime departureTime;
    private LocalDateTime createdAt;
}
