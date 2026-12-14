package com.famari.hr.dto.zkteco;

import com.famari.hr.dto.attendance.AttendanceResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Device page (PHP hr/zkteco/show): device, statistics and the 20 latest attendance rows. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZktecoDeviceDetailDto {

    private ZktecoDeviceResponseDto device;
    private long totalRecords;
    private long todayRecords;
    private long checkInsToday;
    private long checkOutsToday;
    private List<AttendanceResponseDto> recentAttendances;
}
