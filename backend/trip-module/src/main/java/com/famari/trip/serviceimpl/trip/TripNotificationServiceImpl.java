package com.famari.trip.serviceimpl.trip;

import com.famari.common.util.StringUtil;
import com.famari.customer.entity.customer.Customer;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.notification.dto.sms.SmsResultDto;
import com.famari.notification.service.sms.SmsService;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import com.famari.trip.mapper.trip.TripMapper;
import com.famari.trip.service.trip.TripNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripNotificationServiceImpl implements TripNotificationService {

    private static final DateTimeFormatter SMS_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String STARTED_MESSAGE = "Trip has started. Safe travels!";
    private static final String CANCELLED_MESSAGE = "Trip has been cancelled. Please contact dispatch for more information.";

    private final SmsService smsService;
    private final TripMapper tripMapper;

    @Override
    public String notifyAssignment(Trip trip) {
        Driver driver = trip.getDriver();
        Customer customer = trip.getCustomer();

        Map<String, String> details = new HashMap<>();
        details.put("driver_name", nullToEmpty(tripMapper.driverName(driver)));
        details.put("vehicle", vehicleLabel(trip.getVehicle()));
        details.put("origin", trip.getOrigin());
        details.put("destination", trip.getDestination());
        details.put("departure_time", trip.getDepartureTime() == null ? "N/A" : trip.getDepartureTime().format(SMS_DATE_TIME));
        details.put("customer", customer == null ? "" : nullToEmpty(customer.getName()));

        SmsResultDto driverResult = driver != null && StringUtil.hasText(driver.getPhone())
                ? send(trip, "driver", driver.getPhone(), phone -> smsService.sendTripAssignmentSms(phone, details))
                : null;
        SmsResultDto customerResult = customer != null && StringUtil.hasText(customer.getPhone())
                ? send(trip, "customer", customer.getPhone(), phone -> smsService.sendTripAssignmentSms(phone, details))
                : null;
        return assignmentMessage(driverResult, customerResult);
    }

    @Override
    public void notifyStatusChange(Trip trip, TripStatus oldStatus) {
        TripStatus status = trip.getStatus();
        if (status == null || status == oldStatus) {
            return;
        }
        Driver driver = trip.getDriver();
        Customer customer = trip.getCustomer();
        String driverPhone = driver == null ? null : StringUtil.trimToNull(driver.getPhone());
        String customerPhone = customer == null ? null : StringUtil.trimToNull(customer.getPhone());

        Function<String, SmsResultDto> sender;
        switch (status) {
            case COMPLETED -> {
                Map<String, String> details = new HashMap<>();
                details.put("origin", trip.getOrigin());
                details.put("destination", trip.getDestination());
                details.put("driver_name", nullToEmpty(tripMapper.driverName(driver)));
                details.put("vehicle", vehicleLabel(trip.getVehicle()));
                details.put("completion_time", LocalDateTime.now().format(SMS_DATE_TIME));
                sender = phone -> smsService.sendTripCompletionSms(phone, details);
            }
            case IN_PROGRESS, CANCELLED -> {
                Map<String, String> details = new HashMap<>();
                details.put("origin", trip.getOrigin());
                details.put("destination", trip.getDestination());
                details.put("vehicle", vehicleLabel(trip.getVehicle()));
                details.put("status", StringUtil.humanize(status.name()));
                details.put("update_message", status == TripStatus.IN_PROGRESS ? STARTED_MESSAGE : CANCELLED_MESSAGE);
                sender = phone -> smsService.sendTripUpdateSms(phone, details);
            }
            default -> {
                return; // back to SCHEDULED: PHP sent nothing
            }
        }
        if (driverPhone != null) {
            send(trip, "driver", driverPhone, sender);
        }
        if (customerPhone != null) {
            send(trip, "customer", customerPhone, sender);
        }
    }

    /** Calls the SMS service; any failure (returned or thrown) becomes a failed result and a log line. */
    private SmsResultDto send(Trip trip, String recipient, String phone, Function<String, SmsResultDto> sender) {
        SmsResultDto result;
        try {
            result = sender.apply(phone);
        } catch (RuntimeException ex) {
            result = SmsResultDto.failed(ex.getMessage());
        }
        if (result == null) {
            result = SmsResultDto.failed("No response from the SMS service");
        }
        if (!result.isSuccess()) {
            log.warn("Trip {} SMS to {} ({}) failed: {}", trip.getId(), recipient, phone, result.getError());
        }
        return result;
    }

    /** Same wording as PHP TripController::store. */
    private String assignmentMessage(SmsResultDto driverResult, SmsResultDto customerResult) {
        StringBuilder sb = new StringBuilder();
        boolean driverFailed = driverResult != null && !driverResult.isSuccess();
        boolean customerFailed = customerResult != null && !customerResult.isSuccess();
        if (driverResult != null && driverResult.isSuccess()) {
            sb.append(" SMS sent to driver.");
        }
        if (customerResult != null && customerResult.isSuccess()) {
            sb.append(" SMS sent to customer.");
        }
        if (driverFailed || customerFailed) {
            sb.append(" SMS failed for: ");
            if (driverFailed) {
                sb.append("driver");
            }
            if (customerFailed) {
                sb.append(driverFailed ? " and customer" : "customer");
            }
        }
        return sb.toString();
    }

    private String vehicleLabel(Vehicle vehicle) {
        return vehicle == null || StringUtil.isBlank(vehicle.getRegistrationNumber()) ? "N/A" : vehicle.getRegistrationNumber();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
