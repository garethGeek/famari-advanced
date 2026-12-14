package com.famari.tracking.dto.device;

import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.enums.device.TrackingDeviceStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Create / update a GPS tracking device (PHP storeDevice / updateDevice validation).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingDeviceRequestDto {

    /** Vehicle carrying the device; optional (can be assigned later). A vehicle can have only one device. */
    @Positive
    private Long vehicleId;

    /** Unique device identifier, usually the 15-digit IMEI. Devices send it with every GPS message. */
    @NotBlank
    @Size(max = 255)
    private String deviceId;

    @NotBlank
    @Pattern(regexp = TrackingConstants.DEVICE_TYPE_PATTERN, message = TrackingConstants.DEVICE_TYPE_MESSAGE)
    private String deviceType;

    @Size(max = 255)
    private String deviceModel;

    @Size(max = 255)
    private String simCardNumber;

    @Size(max = 255)
    private String phoneNumber;

    /** Defaults to ACTIVE. Only ACTIVE devices may post GPS data. */
    private TrackingDeviceStatus status;

    /** Optional device settings as a JSON object text. */
    @Size(max = 20000)
    private String configuration;

    @Size(max = 5000)
    private String notes;
}
