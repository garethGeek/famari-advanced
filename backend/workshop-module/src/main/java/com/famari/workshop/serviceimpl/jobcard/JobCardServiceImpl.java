package com.famari.workshop.serviceimpl.jobcard;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.entity.BaseEntity;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.workshop.dto.jobcard.JobCardCompleteRequestDto;
import com.famari.workshop.dto.jobcard.JobCardDefaultsDto;
import com.famari.workshop.dto.jobcard.JobCardRequestDto;
import com.famari.workshop.dto.jobcard.JobCardResponseDto;
import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.enums.jobcard.JobCardPriority;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import com.famari.workshop.mapper.jobcard.JobCardMapper;
import com.famari.workshop.repository.jobcard.JobCardRepository;
import com.famari.workshop.repository.request.MaintenanceRequestRepository;
import com.famari.workshop.repository.requisition.RequisitionListItemRepository;
import com.famari.workshop.repository.requisition.RequisitionListRepository;
import com.famari.workshop.service.jobcard.JobCardService;
import com.famari.workshop.util.jobcard.JobCardWorkflow;
import com.famari.workshop.util.requisition.RequisitionWorkflow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobCardServiceImpl implements JobCardService {

    private static final String NUMBER_PREFIX = "JC";
    private static final int NUMBER_PADDING = 4;

    private final JobCardRepository jobCardRepository;
    private final RequisitionListRepository requisitionListRepository;
    private final RequisitionListItemRepository requisitionListItemRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final UserRepository userRepository;
    private final JobCardMapper jobCardMapper;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<JobCardResponseDto> search(String search, JobCardStatus status, JobCardPriority priority,
                                           Long vehicleId, Long assignedToId, Pageable pageable) {
        Specification<JobCard> spec = Specification
                .where(SpecificationUtil.<JobCard>search(search, "jobCardNumber", "title",
                        "vehicle.registrationNumber", "vehicle.make", "vehicle.model"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("priority", priority))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("assignedTo.id", assignedToId));
        return jobCardRepository.findAll(spec, pageable).map(jobCardMapper::toListDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(boolean openOnly) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        List<JobCard> cards = openOnly
                ? jobCardRepository.findByStatusNotIn(JobCardWorkflow.CLOSED, sort)
                : jobCardRepository.findAll(sort);
        return cards.stream().map(jobCardMapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobCardDefaultsDto defaultsFromMaintenanceRequest(Long maintenanceRequestId) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(maintenanceRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request", maintenanceRequestId));
        Vehicle vehicle = request.getVehicle();
        return JobCardDefaultsDto.builder()
                .maintenanceRequestId(request.getId())
                .maintenanceRequestTitle(request.getTitle())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleName(JobCardMapper.vehicleName(vehicle))
                .title(request.getTitle())
                .description(request.getDescription())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public JobCardResponseDto getById(Long id) {
        return toDetail(findDetailed(id));
    }

    @Override
    @Transactional
    public JobCardResponseDto create(JobCardRequestDto request) {
        JobCard jobCard = new JobCard();
        jobCard.setJobCardNumber(nextJobCardNumber());
        jobCard.setVehicle(findVehicle(request.getVehicleId()));
        jobCard.setMaintenanceRequest(request.getMaintenanceRequestId() == null
                ? null
                : maintenanceRequestRepository.findById(request.getMaintenanceRequestId())
                        .orElseThrow(() -> new ResourceNotFoundException("Maintenance request", request.getMaintenanceRequestId())));
        jobCard.setCreatedByUser(currentUser());
        jobCard.setStatus(JobCardStatus.CREATED);
        applyEditableFields(jobCard, request);
        jobCardRepository.saveAndFlush(jobCard);

        auditTrail.log("job_card.created", "JobCard", jobCard.getId(), summary(jobCard));
        return jobCardMapper.toDetailDto(jobCard, List.of(), Map.of());
    }

    @Override
    @Transactional
    public JobCardResponseDto update(Long id, JobCardRequestDto request) {
        JobCard jobCard = findDetailed(id);
        if (!JobCardWorkflow.isEditable(jobCard.getStatus())) {
            throw new InvalidStateException("Cannot edit job card that is in progress or completed.");
        }
        if (!Objects.equals(jobCard.getVehicle().getId(), request.getVehicleId())) {
            jobCard.setVehicle(findVehicle(request.getVehicleId()));
        }
        applyEditableFields(jobCard, request);
        jobCardRepository.saveAndFlush(jobCard);

        auditTrail.log("job_card.updated", "JobCard", jobCard.getId(), summary(jobCard));
        return toDetail(jobCard);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        JobCard jobCard = find(id);
        String message = "Cannot delete job card that has been in progress or has requisitions.";
        if (jobCard.getStatus() != JobCardStatus.CREATED) {
            throw new InvalidStateException(message);
        }
        if (requisitionListRepository.countByJobCardId(id) > 0) {
            throw new DataInUseException(message);
        }
        auditTrail.log("job_card.deleted", "JobCard", jobCard.getId(), summary(jobCard));
        jobCardRepository.delete(jobCard);
    }

    @Override
    @Transactional
    public JobCardResponseDto markInProgress(Long id) {
        JobCard jobCard = findDetailed(id);
        if (!JobCardWorkflow.STARTABLE.contains(jobCard.getStatus())) {
            throw new InvalidStateException("Only created or on-hold job cards can be started.");
        }
        List<RequisitionList> requisitions = requisitionListRepository.findByJobCardIdOrderByCreatedAtDesc(id);
        if (!JobCardWorkflow.allRequisitionsApproved(statuses(requisitions))) {
            throw new InvalidStateException("Cannot start job card until all requisitions are approved.");
        }
        JobCardStatus previous = jobCard.getStatus();
        jobCard.setStatus(JobCardStatus.IN_PROGRESS);
        if (jobCard.getStartedAt() == null) {
            jobCard.setStartedAt(DateUtil.now());
        }
        jobCardRepository.saveAndFlush(jobCard);

        auditTrail.logChange("job_card.started", "JobCard", jobCard.getId(),
                Map.of("status", previous), Map.of("status", jobCard.getStatus()));
        return jobCardMapper.toDetailDto(jobCard, requisitions, itemCounts(requisitions));
    }

    @Override
    @Transactional
    public JobCardResponseDto markOnHold(Long id, String reason) {
        JobCard jobCard = findDetailed(id);
        if (!JobCardWorkflow.isHoldable(jobCard.getStatus())) {
            throw new InvalidStateException("Only created or in-progress job cards can be put on hold.");
        }
        JobCardStatus previous = jobCard.getStatus();
        jobCard.setStatus(JobCardStatus.ON_HOLD);
        String cleanReason = StringUtil.trimToNull(reason);
        if (cleanReason != null) {
            jobCard.setNotes(appendLine(jobCard.getNotes(), "On Hold: " + cleanReason));
        }
        jobCardRepository.saveAndFlush(jobCard);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("status", jobCard.getStatus());
        details.put("reason", cleanReason);
        auditTrail.logChange("job_card.on_hold", "JobCard", jobCard.getId(), Map.of("status", previous), details);
        return toDetail(jobCard);
    }

    @Override
    @Transactional
    public JobCardResponseDto markCompleted(Long id, JobCardCompleteRequestDto request) {
        JobCard jobCard = findDetailed(id);
        if (!JobCardWorkflow.isCompletable(jobCard.getStatus())) {
            throw new InvalidStateException("Cannot complete a job card that is not in progress.");
        }
        LocalDateTime now = DateUtil.now();
        jobCard.setStatus(JobCardStatus.COMPLETED);
        jobCard.setCompletedAt(now);
        jobCard.setWorkSummary(request.getWorkSummary().trim());
        if (request.getActualCost() != null) {
            jobCard.setActualCost(MoneyUtil.round(request.getActualCost()));
        }
        if (request.getActualHours() != null) {
            jobCard.setActualHours(request.getActualHours());
        }
        String notes = StringUtil.trimToNull(request.getNotes());
        if (notes != null) {
            jobCard.setNotes(appendLine(jobCard.getNotes(), notes));
        }

        // PHP: closing the job card closes its requisition lists (rejected ones keep their status)
        List<RequisitionList> requisitions = requisitionListRepository.findByJobCardIdOrderByCreatedAtDesc(id);
        int closed = 0;
        for (RequisitionList requisition : requisitions) {
            if (RequisitionWorkflow.isOpen(requisition.getStatus())) {
                RequisitionWorkflow.complete(requisition, now);
                closed++;
            }
        }
        jobCardRepository.saveAndFlush(jobCard);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("job_card_number", jobCard.getJobCardNumber());
        details.put("actual_cost", jobCard.getActualCost());
        details.put("actual_hours", jobCard.getActualHours());
        details.put("requisitions_completed", closed);
        auditTrail.log("job_card.completed", "JobCard", jobCard.getId(), details);
        return jobCardMapper.toDetailDto(jobCard, requisitions, itemCounts(requisitions));
    }

    // ------------------------------------------------------------------ helpers

    private JobCard find(Long id) {
        return jobCardRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job card", id));
    }

    private JobCard findDetailed(Long id) {
        return jobCardRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Job card", id));
    }

    private JobCardResponseDto toDetail(JobCard jobCard) {
        List<RequisitionList> requisitions = requisitionListRepository.findByJobCardIdOrderByCreatedAtDesc(jobCard.getId());
        return jobCardMapper.toDetailDto(jobCard, requisitions, itemCounts(requisitions));
    }

    private Map<Long, Long> itemCounts(List<RequisitionList> requisitions) {
        return requisitionListItemRepository.itemCountMap(requisitions.stream().map(BaseEntity::getId).toList());
    }

    private static List<RequisitionListStatus> statuses(List<RequisitionList> requisitions) {
        return requisitions.stream().map(RequisitionList::getStatus).toList();
    }

    /** Fields shared by create and update (PHP validated fields). */
    private void applyEditableFields(JobCard jobCard, JobCardRequestDto request) {
        jobCard.setAssignedTo(findEmployee(request.getAssignedToId()));
        jobCard.setTitle(request.getTitle().trim());
        jobCard.setDescription(request.getDescription().trim());
        jobCard.setPriority(request.getPriority());
        jobCard.setDiagnosis(StringUtil.trimToNull(request.getDiagnosis()));
        jobCard.setEstimatedCost(request.getEstimatedCost() == null ? null : MoneyUtil.round(request.getEstimatedCost()));
        jobCard.setEstimatedHours(request.getEstimatedHours());
        jobCard.setCurrentMileage(request.getCurrentMileage());
        jobCard.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    private Vehicle findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId).orElseThrow(() -> new ResourceNotFoundException("Vehicle", vehicleId));
    }

    private Employee findEmployee(Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return employeeRepository.findById(employeeId).orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
    }

    private User currentUser() {
        Long userId = loggedUser.require().id();
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    /** PHP JobCard::generateJobCardNumber(): JC + yyyyMMdd + 4-digit daily sequence. */
    private String nextJobCardNumber() {
        String prefix = NUMBER_PREFIX + DateUtil.today().format(DateUtil.YYYYMMDD);
        String last = jobCardRepository.findTopByJobCardNumberStartingWithOrderByJobCardNumberDesc(prefix)
                .map(JobCard::getJobCardNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, NUMBER_PADDING);
    }

    private static String appendLine(String existing, String line) {
        return StringUtil.isBlank(existing) ? line : existing + "\n" + line;
    }

    private static Map<String, Object> summary(JobCard jobCard) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("job_card_number", jobCard.getJobCardNumber());
        details.put("vehicle_id", jobCard.getVehicle() == null ? null : jobCard.getVehicle().getId());
        details.put("title", jobCard.getTitle());
        details.put("priority", jobCard.getPriority());
        details.put("status", jobCard.getStatus());
        return details;
    }
}
