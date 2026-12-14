package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** PHP ZktecoController::generateBiometricCredentials. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiometricCredentialsDto {

    private Long employeeId;
    private String employeeName;
    private Integer biometricId;
    private String cardNumber;
    private String devicePassword;
}
