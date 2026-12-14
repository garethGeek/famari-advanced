package com.famari.fleet.serviceimpl.driver;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.constants.FleetConstants;
import com.famari.fleet.dto.driver.DriverCreateRequestDto;
import com.famari.fleet.dto.driver.DriverEmployeeDto;
import com.famari.fleet.dto.driver.DriverResponseDto;
import com.famari.fleet.dto.driver.DriverStatsDto;
import com.famari.fleet.dto.driver.DriverUpdateRequestDto;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.driver.DriverType;
import com.famari.fleet.mapper.driver.DriverMapper;
import com.famari.fleet.repository.driver.DriverRepository;
import com.famari.fleet.service.driver.DriverService;
import com.famari.fleet.util.SortGuard;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.repository.employee.EmployeeRepository;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private static final String DRIVER = "Driver";

    private final DriverRepository driverRepository;
    private final EmployeeRepository employeeRepository;
    private final DriverMapper driverMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<DriverResponseDto> search(String search, DriverStatus status, DriverType type, Boolean expiring,
                                          Pageable pageable) {
        Specification<Driver> spec = Specification
                .where(SpecificationUtil.<Driver>search(search, "firstName", "lastName", "licenseNumber", "email",
                        "employee.employeeNumber", "employee.department"))
                .and(SpecificationUtil.equal("status", status))
                .and(typeIs(type))
                .and(licenceExpiringSoon(expiring));
        Pageable safe = SortGuard.restrict(pageable, FleetConstants.DRIVER_SORT_FIELDS, "createdAt");
        return driverRepository.findAll(spec, safe).map(driverMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public DriverStatsDto stats() {
        return DriverStatsDto.builder()
                .totalDrivers(driverRepository.count())
                .activeDrivers(driverRepository.countByStatus(DriverStatus.ACTIVE))
                .employeeDrivers(driverRepository.countByEmployeeIsNotNull())
                .externalDrivers(driverRepository.countByEmployeeIsNull())
                .expiringSoon(driverRepository.countByLicenseExpiryLessThanEqual(expiryAlertLimit()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(DriverStatus status) {
        Specification<Driver> spec = Specification.where(SpecificationUtil.equal("status", status));
        return driverRepository.findAll(spec, Sort.by("firstName", "lastName")).stream()
                .map(driverMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponseDto getById(Long id) {
        Driver driver = find(id);
        return driverMapper.toDetailDto(driver,
                driverRepository.countTrips(id),
                driverRepository.findRecentTrips(id, FleetConstants.DRIVER_RECENT_TRIPS));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverEmployeeDto> availableEmployees() {
        Specification<Employee> activeWithoutDriver = (root, query, cb) -> {
            Subquery<Long> drivers = query.subquery(Long.class);
            Root<Driver> driver = drivers.from(Driver.class);
            drivers.select(driver.get("id")).where(cb.equal(driver.get("employee"), root));
            return cb.and(cb.isTrue(root.<Boolean>get("isActive")), cb.not(cb.exists(drivers)));
        };
        return employeeRepository.findAll(activeWithoutDriver, Sort.by("firstName", "lastName")).stream()
                .map(driverMapper::toEmployeeDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverEmployeeDto employeeDetails(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .map(driverMapper::toEmployeeDto)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
    }

    @Override
    @Transactional
    public DriverResponseDto create(DriverCreateRequestDto request) {
        String licenseNumber = request.getLicenseNumber().trim();
        if (driverRepository.existsByLicenseNumberIgnoreCase(licenseNumber)) {
            throw new DuplicateResourceException("The license number " + licenseNumber + " has already been taken");
        }

        Driver driver = new Driver();
        if (request.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(request.getEmployeeId())
                    .orElseThrow(() -> new BadRequestException("The selected employee does not exist"));
            if (driverRepository.existsByEmployeeId(employee.getId())) {
                throw new DuplicateResourceException("This employee is already registered as a driver");
            }
            driver.setEmployee(employee);
            driver.setFirstName(employee.getFirstName());
            driver.setLastName(employee.getLastName());
            driver.setEmail(employee.getEmail());
            driver.setPhone(employee.getPhone());
        } else {
            String email = normalizeEmail(request.getEmail());
            if (email != null && driverRepository.existsByEmailIgnoreCase(email)) {
                throw new DuplicateResourceException("The email " + email + " has already been taken");
            }
            driver.setFirstName(request.getFirstName().trim());
            driver.setLastName(request.getLastName().trim());
            driver.setEmail(email);
            driver.setPhone(StringUtil.trimToNull(request.getPhone()));
        }
        driver.setLicenseNumber(licenseNumber);
        driver.setLicenseExpiry(request.getLicenseExpiry());
        driver.setStatus(request.getStatus());
        driverRepository.save(driver);

        auditTrail.log("driver.created", DRIVER, driver.getId(), auditDetails(driver));
        return driverMapper.toDto(driver);
    }

    @Override
    @Transactional
    public DriverResponseDto update(Long id, DriverUpdateRequestDto request) {
        Driver driver = find(id);
        String licenseNumber = request.getLicenseNumber().trim();
        if (driverRepository.existsByLicenseNumberIgnoreCaseAndIdNot(licenseNumber, id)) {
            throw new DuplicateResourceException("The license number " + licenseNumber + " has already been taken");
        }
        String email = normalizeEmail(request.getEmail());
        if (email != null && driverRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("The email " + email + " has already been taken");
        }
        Map<String, Object> before = auditDetails(driver);
        driver.setFirstName(request.getFirstName().trim());
        driver.setLastName(request.getLastName().trim());
        driver.setEmail(email);
        driver.setPhone(StringUtil.trimToNull(request.getPhone()));
        driver.setLicenseNumber(licenseNumber);
        driver.setLicenseExpiry(request.getLicenseExpiry());
        driver.setStatus(request.getStatus());
        driverRepository.save(driver);

        auditTrail.logChange("driver.updated", DRIVER, driver.getId(), before, auditDetails(driver));
        return driverMapper.toDto(driver);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Driver driver = find(id);
        long trips = driverRepository.countTrips(id);
        if (trips > 0) {
            throw new DataInUseException("Driver " + driverMapper.toLookup(driver).getName()
                    + " cannot be deleted because they have " + trips
                    + " trip(s). Set the status to Inactive instead.");
        }
        int detached = driverRepository.detachFuelRecords(id);
        Map<String, Object> details = auditDetails(driver);
        details.put("fuel_records_detached", detached);
        auditTrail.log("driver.deleted", DRIVER, driver.getId(), details);
        driverRepository.delete(driver);
        driverRepository.flush();
    }

    private Driver find(Long id) {
        return driverRepository.findWithEmployeeById(id).orElseThrow(() -> new ResourceNotFoundException(DRIVER, id));
    }

    private LocalDate expiryAlertLimit() {
        return DateUtil.today().plusDays(FleetConstants.LICENSE_EXPIRY_ALERT_DAYS);
    }

    private Specification<Driver> typeIs(DriverType type) {
        return (root, query, cb) -> {
            if (type == null) {
                return null;
            }
            return type == DriverType.EMPLOYEE ? cb.isNotNull(root.get("employee")) : cb.isNull(root.get("employee"));
        };
    }

    private Specification<Driver> licenceExpiringSoon(Boolean expiring) {
        return (root, query, cb) -> {
            if (!Boolean.TRUE.equals(expiring)) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("licenseExpiry"), expiryAlertLimit());
        };
    }

    private static String normalizeEmail(String email) {
        String trimmed = StringUtil.trimToNull(email);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private Map<String, Object> auditDetails(Driver driver) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("name", driverMapper.toLookup(driver).getName());
        details.put("license_number", driver.getLicenseNumber());
        details.put("license_expiry", driver.getLicenseExpiry());
        details.put("status", driver.getStatus());
        details.put("employee_id", driver.getEmployee() != null ? driver.getEmployee().getId() : null);
        return details;
    }
}
