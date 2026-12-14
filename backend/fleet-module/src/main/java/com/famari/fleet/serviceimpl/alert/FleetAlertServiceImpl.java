package com.famari.fleet.serviceimpl.alert;

import com.famari.common.util.DateUtil;
import com.famari.fleet.dto.alert.LicenseExpiryAlertDto;
import com.famari.fleet.dto.driver.DriverResponseDto;
import com.famari.fleet.enums.driver.LicenseStatus;
import com.famari.fleet.mapper.driver.DriverMapper;
import com.famari.fleet.repository.driver.DriverRepository;
import com.famari.fleet.service.alert.FleetAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FleetAlertServiceImpl implements FleetAlertService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;

    @Override
    @Transactional(readOnly = true)
    public LicenseExpiryAlertDto licenseExpiry(int days) {
        List<DriverResponseDto> drivers = driverRepository
                .findByLicenseExpiryLessThanEqualOrderByLicenseExpiryAsc(DateUtil.today().plusDays(days))
                .stream()
                .map(driverMapper::toDto)
                .toList();
        long expired = drivers.stream().filter(d -> d.getLicenseStatus() == LicenseStatus.EXPIRED).count();
        return LicenseExpiryAlertDto.builder()
                .days(days)
                .expiringSoon(drivers.size())
                .expired(expired)
                .drivers(drivers)
                .build();
    }
}
