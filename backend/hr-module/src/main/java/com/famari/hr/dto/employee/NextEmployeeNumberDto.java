package com.famari.hr.dto.employee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** PHP HRController::getNextEmployeeNumber. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NextEmployeeNumberDto {

    private String nextEmployeeNumber;
    private String format;
    private String year;
}
