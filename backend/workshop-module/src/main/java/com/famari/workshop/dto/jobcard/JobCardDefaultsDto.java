package com.famari.workshop.dto.jobcard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pre-filled values for a new job card raised from a maintenance request
 * (PHP JobCardController@create with ?maintenance_request_id=).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardDefaultsDto {

    private Long maintenanceRequestId;
    private String maintenanceRequestTitle;
    private Long vehicleId;
    private String vehicleName;
    private String title;
    private String description;
}
