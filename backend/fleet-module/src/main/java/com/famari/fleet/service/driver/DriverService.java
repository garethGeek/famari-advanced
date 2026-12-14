package com.famari.fleet.service.driver;

import com.famari.common.dto.LookupDto;
import com.famari.fleet.dto.driver.DriverCreateRequestDto;
import com.famari.fleet.dto.driver.DriverEmployeeDto;
import com.famari.fleet.dto.driver.DriverResponseDto;
import com.famari.fleet.dto.driver.DriverStatsDto;
import com.famari.fleet.dto.driver.DriverUpdateRequestDto;
import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.driver.DriverType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Fleet drivers (PHP FleetController driver methods).
 */
public interface DriverService {

    /**
     * @param search   first/last name, licence number, email, employee number or department
     * @param type     EMPLOYEE (linked to an employee) or EXTERNAL
     * @param expiring true = licence expiring within 30 days (expired included)
     */
    Page<DriverResponseDto> search(String search, DriverStatus status, DriverType type, Boolean expiring,
                                   Pageable pageable);

    DriverStatsDto stats();

    List<LookupDto> lookup(DriverStatus status);

    /** Driver with employee details, trip count and the latest trips. */
    DriverResponseDto getById(Long id);

    /** Active employees that are not drivers yet (PHP createDriver). */
    List<DriverEmployeeDto> availableEmployees();

    /** PHP getEmployeeDetails. */
    DriverEmployeeDto employeeDetails(Long employeeId);

    DriverResponseDto create(DriverCreateRequestDto request);

    DriverResponseDto update(Long id, DriverUpdateRequestDto request);

    /** Refused while the driver has trips; fuel records keep their data with the driver removed. */
    void delete(Long id);
}
