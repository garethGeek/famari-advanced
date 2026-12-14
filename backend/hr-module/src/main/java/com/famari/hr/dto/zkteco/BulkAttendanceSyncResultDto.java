package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** PHP ZktecoController::syncAllAttendance. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkAttendanceSyncResultDto {

    private int devicesSynced;
    private int devicesFailed;
    private int totalRecords;
    private int newRecords;
    private int updatedRecords;
    private List<AttendanceSyncResultDto> results;
    private String message;
}
