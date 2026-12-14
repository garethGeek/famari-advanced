package com.famari.hr.mapper.zkteco;

import com.famari.hr.dto.zkteco.ZktecoDeviceResponseDto;
import com.famari.hr.entity.zkteco.ZktecoDevice;
import org.springframework.stereotype.Component;

@Component
public class ZktecoDeviceMapper {

    public ZktecoDeviceResponseDto toDto(ZktecoDevice d) {
        return ZktecoDeviceResponseDto.builder()
                .id(d.getId())
                .name(d.getName())
                .deviceId(d.getDeviceId())
                .serialNumber(d.getSerialNumber())
                .ipAddress(d.getIpAddress())
                .port(d.getPort())
                .location(d.getLocation())
                .model(d.getModel())
                .isActive(Boolean.TRUE.equals(d.getIsActive()))
                .lastSyncAt(d.getLastSyncAt())
                .lastSync(d.getLastSync())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
