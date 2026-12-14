package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** An employee as seen by the device user sync (PHP showEmployeesForSync). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncEmployeeDto {

    private Long id;
    private String employeeNumber;
    private String name;
    private String department;
    private String position;
    private Integer biometricId;
    private String cardNumber;
    private boolean hasDevicePassword;
    private LocalDateTime lastDeviceSync;
    private boolean readyForSync;
    /** "Biometric ID", "Card Number", "Device Password" when not generated yet. */
    private List<String> missingCredentials;
}
