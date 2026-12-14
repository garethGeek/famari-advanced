package com.famari.workshop.serviceimpl.request;

import com.famari.common.util.StringUtil;
import com.famari.hr.entity.employee.Employee;
import com.famari.notification.dto.sms.SmsResultDto;
import com.famari.notification.service.sms.SmsService;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.mapper.request.EmployeeNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * SMS of the maintenance workflow (PHP SmsService calls in MaintenanceWorkflowController).
 * Failures are logged and reported back; they never fail the business action.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaintenanceSmsNotifier {

    private static final DateTimeFormatter SCHEDULE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String UNKNOWN_VEHICLE = "Unknown Vehicle";

    private final SmsService smsService;
    private final WorkshopStaffDirectory staffDirectory;

    /** To the technician just assigned: vehicle, priority, description, scheduled date. */
    public SmsOutcome technicianAssigned(Employee technician, MaintenanceRequest request) {
        if (technician == null || StringUtil.isBlank(technician.getPhone())) {
            return SmsOutcome.skipped();
        }
        Map<String, String> details = new HashMap<>();
        details.put("vehicle", vehicle(request));
        details.put("priority", request.getPriority() == null ? "N/A" : StringUtil.humanize(request.getPriority().name()));
        details.put("description", request.getDescription());
        if (request.getScheduledDate() != null) {
            details.put("scheduled_date", request.getScheduledDate().format(SCHEDULE_FORMAT));
        }
        return send("maintenance assignment", technician.getPhone(),
                phone -> smsService.sendMaintenanceAssignmentSms(phone, details));
    }

    /** To the assigned technician when parts were allocated. */
    public SmsOutcome partsApproved(Employee technician, MaintenanceRequest request) {
        if (technician == null || StringUtil.isBlank(technician.getPhone())) {
            return SmsOutcome.skipped();
        }
        Map<String, String> details = new HashMap<>();
        details.put("request_id", String.valueOf(request.getId()));
        details.put("vehicle", vehicle(request));
        return send("parts approval", technician.getPhone(), phone -> smsService.sendPartsApprovalSms(phone, details));
    }

    /** To supervisors when a part is at or below its minimum stock (or short for a request). */
    public void partsShortage(SparePart part) {
        List<Employee> recipients = staffDirectory.supervisorsWithPhone();
        Map<String, String> details = new HashMap<>();
        details.put("part_name", part.getName() + " (" + part.getPartNumber() + ")");
        details.put("current_stock", String.valueOf(part.getStockQuantity()));
        details.put("minimum_stock", String.valueOf(part.getMinimumStock()));
        for (Employee recipient : recipients) {
            send("parts shortage", recipient.getPhone(), phone -> smsService.sendPartsShortageAlert(phone, details));
        }
    }

    /**
     * To supervisors when work is completed.
     *
     * @return number of recipients and of failed messages
     */
    public CompletionOutcome workCompleted(MaintenanceRequest request, BigDecimal finalCost) {
        List<Employee> recipients = staffDirectory.supervisorsWithPhone();
        Map<String, String> details = new HashMap<>();
        details.put("vehicle", vehicle(request));
        String technician = EmployeeNames.fullName(request.getAssignedTo());
        details.put("technician", StringUtil.hasText(technician) ? technician : "Unknown");
        details.put("status", "Completed");
        if (finalCost != null) {
            details.put("cost", finalCost.toPlainString());
        }
        int failed = 0;
        for (Employee recipient : recipients) {
            SmsOutcome outcome = send("maintenance completion", recipient.getPhone(),
                    phone -> smsService.sendMaintenanceCompletionSms(phone, details));
            if (!outcome.success()) {
                failed++;
            }
        }
        return new CompletionOutcome(recipients.size(), failed);
    }

    private SmsOutcome send(String kind, String phone, Function<String, SmsResultDto> sender) {
        try {
            SmsResultDto result = sender.apply(phone);
            if (result != null && result.isSuccess()) {
                return SmsOutcome.sent();
            }
            String error = result == null ? null : result.getError();
            log.warn("Workshop {} SMS to {} failed: {}", kind, phone, error);
            return SmsOutcome.failed(error);
        } catch (RuntimeException ex) {
            log.warn("Workshop {} SMS to {} failed", kind, phone, ex);
            return SmsOutcome.failed(ex.getMessage());
        }
    }

    private static String vehicle(MaintenanceRequest request) {
        return request.getVehicle() == null || StringUtil.isBlank(request.getVehicle().getRegistrationNumber())
                ? UNKNOWN_VEHICLE : request.getVehicle().getRegistrationNumber();
    }

    /** Completion SMS summary. */
    public record CompletionOutcome(int recipients, int failed) {
    }
}
