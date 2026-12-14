package com.famari.workshop.mapper.jobcard;

import com.famari.common.dto.LookupDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.hr.entity.employee.Employee;
import com.famari.uaa.entity.user.User;
import com.famari.workshop.dto.jobcard.JobCardRequisitionSummaryDto;
import com.famari.workshop.dto.jobcard.JobCardResponseDto;
import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import com.famari.workshop.util.jobcard.JobCardWorkflow;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * JobCard entity -> DTOs. Call inside a transaction (relations are lazy).
 */
@Component
public class JobCardMapper {

    /** List row: flat fields plus the edit flag (the PHP list shows Edit for created / on-hold cards). */
    public JobCardResponseDto toListDto(JobCard jobCard) {
        JobCardResponseDto dto = base(jobCard);
        dto.setCanEdit(JobCardWorkflow.isEditable(jobCard.getStatus()));
        return dto;
    }

    /**
     * Detail: flat fields, requisitions and the workflow flags.
     *
     * @param requisitions requisitions of the job card, newest first
     * @param itemCounts   number of items per requisition id
     */
    public JobCardResponseDto toDetailDto(JobCard jobCard, List<RequisitionList> requisitions, Map<Long, Long> itemCounts) {
        JobCardResponseDto dto = base(jobCard);
        List<RequisitionListStatus> statuses = requisitions.stream().map(RequisitionList::getStatus).toList();
        dto.setRequisitions(requisitions.stream()
                .map(r -> JobCardRequisitionSummaryDto.builder()
                        .id(r.getId())
                        .requisitionNumber(r.getRequisitionNumber())
                        .itemCount(itemCounts.getOrDefault(r.getId(), 0L))
                        .totalAmount(r.getTotalAmount())
                        .status(r.getStatus())
                        .createdAt(r.getCreatedAt())
                        .build())
                .toList());
        dto.setHasActiveRequisitions(statuses.stream().anyMatch(JobCardWorkflow.ACTIVE_REQUISITION::contains));
        dto.setAllRequisitionsApproved(JobCardWorkflow.allRequisitionsApproved(statuses));
        dto.setCanEdit(JobCardWorkflow.isEditable(jobCard.getStatus()));
        dto.setCanStart(JobCardWorkflow.isStartable(jobCard.getStatus(), statuses));
        dto.setCanHold(JobCardWorkflow.isHoldable(jobCard.getStatus()));
        dto.setCanComplete(JobCardWorkflow.isCompletable(jobCard.getStatus()));
        dto.setCanDelete(JobCardWorkflow.isDeletable(jobCard.getStatus(), requisitions.size()));
        dto.setCanAddRequisition(JobCardWorkflow.acceptsRequisitions(jobCard.getStatus()));
        return dto;
    }

    /** Dropdown entry: "JC202612080001 - Brake service", code = job card number. */
    public LookupDto toLookup(JobCard jobCard) {
        return new LookupDto(jobCard.getId(), jobCard.getJobCardNumber() + " - " + jobCard.getTitle(), jobCard.getJobCardNumber());
    }

    /** "make model" (PHP screens). */
    public static String vehicleName(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        String make = vehicle.getMake() == null ? "" : vehicle.getMake();
        String model = vehicle.getModel() == null ? "" : vehicle.getModel();
        return (make + " " + model).trim();
    }

    /** PHP Employee::getNameAttribute(): first name + last name. */
    public static String employeeName(Employee employee) {
        if (employee == null) {
            return null;
        }
        String first = employee.getFirstName() == null ? "" : employee.getFirstName();
        String last = employee.getLastName() == null ? "" : employee.getLastName();
        return (first + " " + last).trim();
    }

    private JobCardResponseDto base(JobCard jobCard) {
        Vehicle vehicle = jobCard.getVehicle();
        User creator = jobCard.getCreatedByUser();
        Employee technician = jobCard.getAssignedTo();
        MaintenanceRequest request = jobCard.getMaintenanceRequest();
        return JobCardResponseDto.builder()
                .id(jobCard.getId())
                .jobCardNumber(jobCard.getJobCardNumber())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleName(vehicleName(vehicle))
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .maintenanceRequestId(request == null ? null : request.getId())
                .maintenanceRequestTitle(request == null ? null : request.getTitle())
                .createdByUserId(creator == null ? null : creator.getId())
                .createdByUserName(creator == null ? null : creator.getName())
                .assignedToId(technician == null ? null : technician.getId())
                .assignedToName(employeeName(technician))
                .title(jobCard.getTitle())
                .description(jobCard.getDescription())
                .priority(jobCard.getPriority())
                .status(jobCard.getStatus())
                .diagnosis(jobCard.getDiagnosis())
                .workSummary(jobCard.getWorkSummary())
                .estimatedCost(jobCard.getEstimatedCost())
                .actualCost(jobCard.getActualCost())
                .estimatedHours(jobCard.getEstimatedHours())
                .actualHours(jobCard.getActualHours())
                .startedAt(jobCard.getStartedAt())
                .completedAt(jobCard.getCompletedAt())
                .currentMileage(jobCard.getCurrentMileage())
                .notes(jobCard.getNotes())
                .createdAt(jobCard.getCreatedAt())
                .updatedAt(jobCard.getUpdatedAt())
                .build();
    }
}
