package com.famari.hr.service.zkteco;

import com.famari.hr.dto.attendance.AttendanceResponseDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceDetailDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceRequestDto;
import com.famari.hr.dto.zkteco.ZktecoDeviceResponseDto;
import org.springframework.data.domain.Page;

import java.util.List;

/** ZKTeco device records (PHP ZktecoController index/store/show/update/destroy/toggleStatus/getAttendanceData). */
public interface ZktecoDeviceService {

    /** All devices, newest first (PHP index). */
    List<ZktecoDeviceResponseDto> list();

    ZktecoDeviceResponseDto getById(Long id);

    /** Device with its attendance counters and the 20 latest attendance rows (PHP show). */
    ZktecoDeviceDetailDto detail(Long id);

    ZktecoDeviceResponseDto create(ZktecoDeviceRequestDto request);

    ZktecoDeviceResponseDto update(Long id, ZktecoDeviceRequestDto request);

    /** Deletes the device and the attendance rows it produced (PHP destroy). */
    void delete(Long id);

    ZktecoDeviceResponseDto toggleStatus(Long id);

    /** Attendance rows produced by the device, newest first (PHP getAttendanceData, 50 per page). */
    Page<AttendanceResponseDto> attendance(Long id, int page, int size);
}
