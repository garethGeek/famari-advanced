package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SyncEmployeesDto {

    private Long deviceId;
    private String deviceName;
    private int totalEmployees;
    private int readyForSync;
    private int withCredentials;
    private List<SyncEmployeeDto> employees;
}
