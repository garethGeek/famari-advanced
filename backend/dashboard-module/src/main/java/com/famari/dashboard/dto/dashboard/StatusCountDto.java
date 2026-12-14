package com.famari.dashboard.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Number of records with one status (e.g. vehicles by status).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusCountDto {

    /** Enum name, e.g. AVAILABLE. */
    private String status;
    private long count;
}
