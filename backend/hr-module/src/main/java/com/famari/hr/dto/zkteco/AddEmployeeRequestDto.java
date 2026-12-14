package com.famari.hr.dto.zkteco;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** PHP ZktecoController::addEmployee: one employee, or every active employee when employeeId is empty. */
@Getter
@Setter
@NoArgsConstructor
public class AddEmployeeRequestDto {

    private Long employeeId;
}
