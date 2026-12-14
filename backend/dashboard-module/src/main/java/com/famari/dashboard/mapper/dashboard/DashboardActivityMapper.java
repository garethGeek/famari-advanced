package com.famari.dashboard.mapper.dashboard;

import com.famari.common.util.StringUtil;
import com.famari.customer.entity.customer.Customer;
import com.famari.dashboard.dto.dashboard.RecentActivityResponseDto;
import com.famari.dashboard.dto.dashboard.UpcomingMaintenanceResponseDto;
import com.famari.dashboard.dto.dashboard.VehicleActivityResponseDto;
import com.famari.dashboard.enums.dashboard.RecentActivityType;
import com.famari.dashboard.enums.dashboard.UpcomingMaintenanceSource;
import com.famari.dashboard.enums.dashboard.VehicleActivityStatus;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.trip.entity.trip.Trip;
import com.famari.workshop.entity.maintenance.MaintenanceRecord;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.schedule.MaintenanceSchedule;
import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entities -> dashboard list DTOs. Call inside a transaction (vehicle and driver are lazy).
 * Titles and descriptions follow the PHP DashboardController texts.
 */
@Component
public class DashboardActivityMapper {

    private static final String UNKNOWN_VEHICLE = "Vehicle";

    // ---- Fleet activity ------------------------------------------------------------------------------------------

    public VehicleActivityResponseDto toVehicleActivity(Vehicle vehicle, Trip lastTrip, long activeTrips,
                                                        VehicleActivityStatus status, boolean maintenanceDue) {
        return VehicleActivityResponseDto.builder()
                .vehicleId(vehicle.getId())
                .registrationNumber(registration(vehicle))
                .vehicleName(vehicleName(vehicle))
                .driverName(lastTrip == null ? null : driverName(lastTrip.getDriver()))
                .status(status)
                .vehicleStatus(vehicle.getStatus() == null ? null : vehicle.getStatus().name())
                .activeTrips(activeTrips)
                .lastActivityAt(lastTrip == null ? null : lastTrip.getCreatedAt())
                .maintenanceDue(maintenanceDue)
                .build();
    }

    // ---- Recent activities ---------------------------------------------------------------------------------------

    public RecentActivityResponseDto fromTrip(Trip trip) {
        String status = trip.getStatus() == null ? null : trip.getStatus().name();
        String origin = StringUtil.hasText(trip.getOrigin()) ? trip.getOrigin() : "Origin";
        String destination = StringUtil.hasText(trip.getDestination()) ? trip.getDestination() : "Destination";
        String vehicle = trip.getVehicle() == null ? UNKNOWN_VEHICLE : registration(trip.getVehicle());
        return activity(RecentActivityType.TRIP, trip.getId(), "Trip " + titleCase(status),
                vehicle + " from " + origin + " to " + destination, status, trip.getTotalCost(), trip.getCreatedAt());
    }

    public RecentActivityResponseDto fromEmployee(Employee employee) {
        return activity(RecentActivityType.EMPLOYEE, employee.getId(), "New Employee",
                fullName(employee.getFirstName(), employee.getLastName()) + " added to system",
                null, null, employee.getCreatedAt());
    }

    public RecentActivityResponseDto fromVehicle(Vehicle vehicle) {
        return activity(RecentActivityType.VEHICLE, vehicle.getId(), "New Vehicle",
                registration(vehicle) + " (" + vehicleName(vehicle) + ") added to fleet",
                null, null, vehicle.getCreatedAt());
    }

    public RecentActivityResponseDto fromCustomer(Customer customer) {
        String phone = StringUtil.hasText(customer.getPhone()) ? " (" + customer.getPhone() + ")" : "";
        return activity(RecentActivityType.CUSTOMER, customer.getId(), "New Customer",
                customer.getName() + " registered" + phone, null, null, customer.getCreatedAt());
    }

    public RecentActivityResponseDto fromMaintenanceRequest(MaintenanceRequest request) {
        String status = request.getStatus() == null ? null : request.getStatus().name();
        String vehicle = request.getVehicle() == null ? UNKNOWN_VEHICLE : registration(request.getVehicle());
        String subject = StringUtil.hasText(request.getTitle()) ? request.getTitle()
                : StringUtil.hasText(request.getDescription()) ? request.getDescription() : "Service request";
        return activity(RecentActivityType.MAINTENANCE, request.getId(), "Maintenance " + titleCase(status),
                vehicle + " - " + subject, status, null, request.getCreatedAt());
    }

    // ---- Upcoming maintenance ------------------------------------------------------------------------------------

    public UpcomingMaintenanceResponseDto fromSchedule(MaintenanceSchedule schedule, LocalDate today) {
        LocalDate due = schedule.getScheduledDate().toLocalDate();
        MaintenanceSchedulePriority priority = schedule.getPriority() == null
                ? MaintenanceSchedulePriority.NORMAL : schedule.getPriority();
        return upcoming(schedule.getId(), UpcomingMaintenanceSource.SCHEDULED, schedule.getVehicle(),
                schedule.getScheduleType(), due,
                schedule.getNextServiceDate() == null ? null : schedule.getNextServiceDate().toLocalDate(),
                priority.name(), today);
    }

    public UpcomingMaintenanceResponseDto fromRecord(MaintenanceRecord record, LocalDate today) {
        return upcoming(record.getId(), UpcomingMaintenanceSource.MAINTENANCE_RECORD, record.getVehicle(),
                record.getType(), record.getNextServiceDate(), null, MaintenanceSchedulePriority.NORMAL.name(), today);
    }

    // ---- Helpers -------------------------------------------------------------------------------------------------

    private UpcomingMaintenanceResponseDto upcoming(Long id, UpcomingMaintenanceSource source, Vehicle vehicle,
                                                    String serviceType, LocalDate due, LocalDate next,
                                                    String priority, LocalDate today) {
        return UpcomingMaintenanceResponseDto.builder()
                .id(id)
                .source(source)
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistration(vehicle == null ? "N/A" : registration(vehicle))
                .vehicleName(vehicle == null ? "" : vehicleName(vehicle))
                .serviceType(titleCase(serviceType))
                .dueDate(due)
                .nextDate(next)
                .priority(priority)
                .daysUntil(ChronoUnit.DAYS.between(today, due))
                .build();
    }

    private static RecentActivityResponseDto activity(RecentActivityType type, Long id, String title, String description,
                                                      String status, BigDecimal amount, LocalDateTime at) {
        return RecentActivityResponseDto.builder()
                .type(type)
                .referenceId(id)
                .title(title)
                .description(description)
                .status(status)
                .amount(amount)
                .occurredAt(at)
                .build();
    }

    private static String registration(Vehicle vehicle) {
        return StringUtil.hasText(vehicle.getRegistrationNumber())
                ? vehicle.getRegistrationNumber() : "Vehicle #" + vehicle.getId();
    }

    private static String vehicleName(Vehicle vehicle) {
        return fullName(vehicle.getMake(), vehicle.getModel());
    }

    private static String driverName(Driver driver) {
        return driver == null ? null : fullName(driver.getFirstName(), driver.getLastName());
    }

    private static String fullName(String first, String last) {
        return ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
    }

    /** "oil_change" / "OIL CHANGE" -> "Oil Change" (PHP ucwords(str_replace('_', ' ', ...))). */
    private static String titleCase(String value) {
        return StringUtil.isBlank(value) ? "" : StringUtil.humanize(value.trim().replaceAll("\\s+", "_"));
    }
}
