package com.famari.fleet.mapper.driver;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.DateUtil;
import com.famari.fleet.constants.FleetConstants;
import com.famari.fleet.dto.driver.DriverEmployeeDto;
import com.famari.fleet.dto.driver.DriverResponseDto;
import com.famari.fleet.dto.driver.DriverTripDto;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.enums.driver.DriverType;
import com.famari.fleet.enums.driver.LicenseStatus;
import com.famari.fleet.repository.driver.DriverTripView;
import com.famari.hr.entity.employee.Employee;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Driver entity -> DTOs. Call inside a transaction (the employee is lazy).
 */
@Component
public class DriverMapper {

    public DriverResponseDto toDto(Driver driver) {
        LocalDate expiry = driver.getLicenseExpiry();
        Employee employee = driver.getEmployee();
        DriverResponseDto.DriverResponseDtoBuilder builder = DriverResponseDto.builder()
                .id(driver.getId())
                .firstName(driver.getFirstName())
                .lastName(driver.getLastName())
                .fullName(fullName(driver.getFirstName(), driver.getLastName()))
                .licenseNumber(driver.getLicenseNumber())
                .licenseExpiry(expiry)
                .licenseStatus(licenseStatus(expiry))
                .daysToLicenseExpiry(expiry == null ? null : DateUtil.daysBetween(DateUtil.today(), expiry))
                .phone(driver.getPhone())
                .email(driver.getEmail())
                .status(driver.getStatus())
                .driverType(employee != null ? DriverType.EMPLOYEE : DriverType.EXTERNAL)
                .createdAt(driver.getCreatedAt())
                .updatedAt(driver.getUpdatedAt());
        if (employee != null) {
            builder.employeeId(employee.getId())
                    .employeeNumber(employee.getEmployeeNumber())
                    .department(employee.getDepartment())
                    .position(employee.getPosition())
                    .hireDate(employee.getHireDate());
        }
        return builder.build();
    }

    public DriverResponseDto toDetailDto(Driver driver, long totalTrips, List<DriverTripView> recentTrips) {
        DriverResponseDto dto = toDto(driver);
        dto.setTotalTrips(totalTrips);
        dto.setRecentTrips(recentTrips.stream().map(this::toTripDto).toList());
        return dto;
    }

    /** name = "First Last", code = licence number. */
    public LookupDto toLookup(Driver driver) {
        return new LookupDto(driver.getId(), fullName(driver.getFirstName(), driver.getLastName()),
                driver.getLicenseNumber());
    }

    public DriverEmployeeDto toEmployeeDto(Employee employee) {
        return DriverEmployeeDto.builder()
                .id(employee.getId())
                .employeeNumber(employee.getEmployeeNumber())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .fullName(fullName(employee.getFirstName(), employee.getLastName()))
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .build();
    }

    public DriverTripDto toTripDto(DriverTripView view) {
        return DriverTripDto.builder()
                .id(view.getId())
                .origin(view.getOrigin())
                .destination(view.getDestination())
                .status(view.getStatus())
                .departureTime(toLocalDateTime(view.getDepartureTime()))
                .createdAt(toLocalDateTime(view.getCreatedAt()))
                .build();
    }

    /**
     * EXPIRED when the expiry is today or earlier (PHP isPast() on a date), EXPIRING_SOON within 30 days.
     */
    public LicenseStatus licenseStatus(LocalDate expiry) {
        if (expiry == null) {
            return null;
        }
        LocalDate today = DateUtil.today();
        if (!expiry.isAfter(today)) {
            return LicenseStatus.EXPIRED;
        }
        if (!expiry.isAfter(today.plusDays(FleetConstants.LICENSE_EXPIRY_ALERT_DAYS))) {
            return LicenseStatus.EXPIRING_SOON;
        }
        return LicenseStatus.VALID;
    }

    private static String fullName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }

    /** Native queries may return java.sql.Timestamp, LocalDateTime, OffsetDateTime or Instant. */
    private static LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (value instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (value instanceof OffsetDateTime odt) {
            return odt.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (value instanceof Instant instant) {
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        if (value instanceof java.util.Date date) {
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        }
        return null;
    }
}
