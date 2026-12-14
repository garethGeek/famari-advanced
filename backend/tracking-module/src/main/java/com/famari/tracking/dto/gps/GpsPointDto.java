package com.famari.tracking.dto.gps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One stored GPS record.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GpsPointDto {

    private Long id;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer speed;
    private Integer heading;
    private Integer altitude;
    private Integer satellites;
    private BigDecimal hdop;
    private Boolean validFix;
    private String address;
    private LocalDateTime gpsTime;
    private BigDecimal odometer;
    private BigDecimal fuelLevel;
    private Boolean ignition;
}
