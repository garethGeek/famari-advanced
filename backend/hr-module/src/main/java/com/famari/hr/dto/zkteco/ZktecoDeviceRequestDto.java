package com.famari.hr.dto.zkteco;

import com.famari.hr.validation.IpAddress;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Create / update a ZKTeco device (PHP ZktecoController::store / update).
 * deviceId is optional on create (generated DEV_ip_timestamp) and required on update.
 */
@Getter
@Setter
@NoArgsConstructor
public class ZktecoDeviceRequestDto {

    @NotBlank(message = "Device name is required")
    @Size(max = 255, message = "Device name may not be longer than 255 characters")
    private String name;

    @Size(max = 255, message = "Device ID may not be longer than 255 characters")
    private String deviceId;

    @NotBlank(message = "Serial number is required")
    @Size(max = 255, message = "Serial number may not be longer than 255 characters")
    private String serialNumber;

    @NotBlank(message = "IP address is required")
    @IpAddress
    private String ipAddress;

    @Min(value = 1, message = "Port must be between 1 and 65535")
    @Max(value = 65535, message = "Port must be between 1 and 65535")
    private Integer port;

    @Size(max = 255, message = "Location may not be longer than 255 characters")
    private String location;

    @Size(max = 255, message = "Model may not be longer than 255 characters")
    private String model;

    /** Defaults to true when omitted (PHP). */
    private Boolean isActive;

    @Size(max = 5000, message = "Notes may not be longer than 5000 characters")
    private String notes;
}
