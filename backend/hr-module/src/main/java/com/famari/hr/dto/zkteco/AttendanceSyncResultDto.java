package com.famari.hr.dto.zkteco;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/** Result of pulling attendance logs from one device (PHP syncAttendance JSON). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSyncResultDto {

    private Long deviceId;
    private String deviceName;
    private boolean success;
    private LocalDate startDate;
    private LocalDate endDate;
    /** Punches read from the device inside the date range. */
    private int totalRecords;
    /** Attendance days created. */
    private int newRecords;
    /** Existing attendance days whose check-in/out changed. */
    private int updatedRecords;
    /** Punches of device users that match no employee. */
    private int skippedRecords;
    private List<String> errors;
    private String message;
}
