package com.famari.workshop.serviceimpl.request;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.hr.entity.employee.Employee;
import com.famari.hr.repository.employee.EmployeeRepository;
import com.famari.workshop.dto.request.AssignTechnicianRequestDto;
import com.famari.workshop.dto.request.CompleteWorkRequestDto;
import com.famari.workshop.dto.request.DiagnosisRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestRequestDto;
import com.famari.workshop.dto.request.MaintenanceRequestResponseDto;
import com.famari.workshop.dto.request.MaintenanceRequestStatsDto;
import com.famari.workshop.dto.request.PartLineRequestDto;
import com.famari.workshop.dto.request.RequestPartsRequestDto;
import com.famari.workshop.entity.request.MaintenanceRequest;
import com.famari.workshop.entity.request.MaintenanceSparePartRequest;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType;
import com.famari.workshop.enums.request.MaintenanceRequestPriority;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus;
import com.famari.workshop.mapper.request.EmployeeNames;
import com.famari.workshop.mapper.request.MaintenanceRequestMapper;
import com.famari.workshop.mapper.request.SparePartRequestMapper;
import com.famari.workshop.repository.purchaseorder.PurchaseOrderRepository;
import com.famari.workshop.repository.request.MaintenanceRequestRepository;
import com.famari.workshop.repository.request.MaintenanceSparePartRequestRepository;
import com.famari.workshop.repository.sparepart.SparePartRepository;
import com.famari.workshop.service.request.MaintenanceRequestService;
import com.famari.workshop.service.request.MaintenanceRequestWorkflow;
import com.famari.workshop.service.request.WorkflowResult;
import jakarta.persistence.criteria.Expression;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaintenanceRequestServiceImpl implements MaintenanceRequestService {

    private static final DateTimeFormatter TITLE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String PRIORITY_SORT = "priority";

    private final MaintenanceRequestRepository requestRepository;
    private final MaintenanceSparePartRequestRepository partRequestRepository;
    private final SparePartRepository sparePartRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final MaintenanceRequestMapper requestMapper;
    private final SparePartRequestMapper partRequestMapper;
    private final WorkshopStaffDirectory staffDirectory;
    private final MaintenanceSmsNotifier smsNotifier;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<MaintenanceRequestResponseDto> search(String search, MaintenanceRequestStatus status,
                                                      MaintenanceRequestPriority priority,
                                                      MaintenanceRequestMaintenanceType maintenanceType,
                                                      Long vehicleId, Long assignedToId, Pageable pageable) {
        Specification<MaintenanceRequest> spec = Specification
                .where(SpecificationUtil.<MaintenanceRequest>search(search, "title", "description", "requestedBy",
                        "vehicle.registrationNumber", "vehicle.make", "vehicle.model"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("priority", priority))
                .and(SpecificationUtil.equal("maintenanceType", maintenanceType))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("assignedTo.id", assignedToId));

        Sort.Order priorityOrder = pageable.getSort().getOrderFor(PRIORITY_SORT);
        if (priorityOrder != null) {
            // Enum text does not sort by urgency in PostgreSQL: rank it (PHP relied on the MySQL ENUM order).
            spec = spec.and(priorityRanking(priorityOrder.isDescending()));
            pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        }
        return requestRepository.findAll(spec, pageable).map(requestMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRequestStatsDto stats() {
        return MaintenanceRequestStatsDto.builder()
                .pending(requestRepository.countByStatus(MaintenanceRequestStatus.PENDING))
                .inProgress(requestRepository.countByStatusIn(MaintenanceRequestWorkflow.IN_PROGRESS_GROUP))
                .completed(requestRepository.countByStatus(MaintenanceRequestStatus.COMPLETED))
                .partsPending(partRequestRepository.countByStatus(MaintenanceSparePartRequestStatus.REQUESTED))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(MaintenanceRequestStatus status, Long vehicleId) {
        Specification<MaintenanceRequest> spec = Specification
                .where(SpecificationUtil.<MaintenanceRequest>equal("status", status))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId));
        return requestRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(requestMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> technicians() {
        return staffDirectory.technicians().stream()
                .map(e -> new LookupDto(e.getId(), EmployeeNames.fullName(e),
                        StringUtil.hasText(e.getPosition()) ? e.getPosition() : e.getDepartment()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRequestResponseDto getById(Long id) {
        return detail(find(id));
    }

    @Override
    @Transactional
    public MaintenanceRequestResponseDto create(MaintenanceRequestRequestDto request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        LocalDateTime now = DateUtil.now();

        MaintenanceRequest entity = new MaintenanceRequest();
        entity.setVehicle(vehicle);
        entity.setRequestedBy(request.getRequestedBy().trim());
        entity.setTitle("Maintenance Request - " + now.format(TITLE_FORMAT));
        entity.setDescription(request.getDescription().trim());
        entity.setPriority(request.getPriority());
        entity.setMaintenanceType(request.getMaintenanceType());
        entity.setStatus(MaintenanceRequestStatus.PENDING);
        entity.setRequestedDate(now);
        entity.setScheduledDate(request.getScheduledDate() == null ? null : request.getScheduledDate().atStartOfDay());
        entity.setEstimatedHours(request.getEstimatedHours());
        entity.setNotes(StringUtil.trimToNull(request.getNotes()));
        requestRepository.save(entity);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("vehicle_id", vehicle.getId());
        details.put("priority", entity.getPriority());
        details.put("maintenance_type", entity.getMaintenanceType());
        details.put("requested_by", entity.getRequestedBy());
        auditTrail.log("maintenance_request.created", "MaintenanceRequest", entity.getId(), details);
        return detail(entity);
    }

    @Override
    @Transactional
    public WorkflowResult<MaintenanceRequestResponseDto> assignTechnician(Long id, AssignTechnicianRequestDto request) {
        MaintenanceRequest entity = find(id);
        requireStatus(entity, MaintenanceRequestWorkflow.CAN_ASSIGN, "A technician can only be assigned before work starts.");
        Employee technician = employeeRepository.findById(request.getTechnicianId())
                .orElseThrow(() -> new BadRequestException("The selected technician does not exist."));
        if (!Boolean.TRUE.equals(technician.getIsActive())) {
            throw new BadRequestException("The selected technician is not an active employee.");
        }

        Long previous = entity.getAssignedTo() == null ? null : entity.getAssignedTo().getId();
        entity.setAssignedTo(technician);
        entity.setStatus(MaintenanceRequestStatus.INSPECTING);
        requestRepository.save(entity);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("technician_id", technician.getId());
        details.put("previous_technician_id", previous);
        auditTrail.log("maintenance_request.technician_assigned", "MaintenanceRequest", entity.getId(), details);

        SmsOutcome sms = smsNotifier.technicianAssigned(technician, entity);
        String message;
        if (!sms.attempted()) {
            message = "Technician assigned successfully.";
        } else if (sms.success()) {
            message = "Technician assigned successfully. SMS notification sent to " + EmployeeNames.fullName(technician) + ".";
        } else {
            message = "Technician assigned successfully, but SMS notification failed: " + sms.error();
        }
        return new WorkflowResult<>(detail(entity), message);
    }

    @Override
    @Transactional
    public MaintenanceRequestResponseDto updateDiagnosis(Long id, DiagnosisRequestDto request) {
        MaintenanceRequest entity = find(id);
        requireStatus(entity, MaintenanceRequestWorkflow.CAN_DIAGNOSE,
                "The diagnosis can only be entered after a technician is assigned and before the work is closed.");
        if (entity.getAssignedTo() == null) {
            throw new InvalidStateException("Assign a technician before entering the diagnosis.");
        }
        MaintenanceRequestStatus before = entity.getStatus();
        entity.setInitialDiagnosis(request.getDiagnosis().trim());
        entity.setEstimatedCost(request.getEstimatedCost() == null ? null : MoneyUtil.round(request.getEstimatedCost()));
        entity.setActualHours(request.getActualHours());
        entity.setStatus(MaintenanceRequestStatus.IN_PROGRESS);
        if (entity.getStartedDate() == null) {
            entity.setStartedDate(DateUtil.now());
        }
        requestRepository.save(entity);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("previous_status", before);
        details.put("estimated_cost", entity.getEstimatedCost());
        details.put("actual_hours", entity.getActualHours());
        auditTrail.log("maintenance_request.diagnosis_updated", "MaintenanceRequest", entity.getId(), details);
        return detail(entity);
    }

    @Override
    @Transactional
    public MaintenanceRequestResponseDto requestParts(Long id, RequestPartsRequestDto request) {
        MaintenanceRequest entity = find(id);
        requireStatus(entity, MaintenanceRequestWorkflow.CAN_REQUEST_PARTS,
                "Parts can only be requested while the maintenance request is being worked on.");

        // Same part twice in one request: one line with the total quantity.
        Map<Long, Integer> quantities = request.getItems().stream()
                .collect(Collectors.toMap(PartLineRequestDto::getSparePartId, PartLineRequestDto::getQuantity,
                        Integer::sum, LinkedHashMap::new));
        Map<Long, SparePart> parts = sparePartRepository.findAllById(quantities.keySet()).stream()
                .collect(Collectors.toMap(SparePart::getId, Function.identity()));
        if (parts.size() != quantities.size()) {
            throw new BadRequestException("One or more selected spare parts do not exist.");
        }

        LocalDateTime now = DateUtil.now();
        String justification = StringUtil.trimToNull(request.getJustification());
        List<MaintenanceSparePartRequest> created = quantities.entrySet().stream().map(e -> {
            SparePart part = parts.get(e.getKey());
            MaintenanceSparePartRequest line = new MaintenanceSparePartRequest();
            line.setMaintenanceRequest(entity);
            line.setSparePart(part);
            line.setQuantityRequested(e.getValue());
            line.setStatus(MaintenanceSparePartRequestStatus.REQUESTED);
            line.setEstimatedCost(MoneyUtil.multiply(part.getUnitCost(), e.getValue()));
            line.setJustification(justification);
            line.setRequestedDate(now);
            return line;
        }).toList();
        partRequestRepository.saveAll(created);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("parts", quantities);
        auditTrail.log("maintenance_request.parts_requested", "MaintenanceRequest", entity.getId(), details);
        return detail(entity);
    }

    @Override
    @Transactional
    public WorkflowResult<MaintenanceRequestResponseDto> complete(Long id, CompleteWorkRequestDto request) {
        MaintenanceRequest entity = find(id);
        requireStatus(entity, MaintenanceRequestWorkflow.CAN_COMPLETE,
                "Only work in progress (diagnosed, with its parts available) can be completed.");
        LocalDate completionDate = request.getCompletionDate();
        entity.setFinalReport(request.getCompletionNotes().trim());
        entity.setActualCost(request.getFinalCost() == null ? null : MoneyUtil.round(request.getFinalCost()));
        entity.setCompletedDate(completionDate.equals(DateUtil.today()) ? DateUtil.now() : completionDate.atStartOfDay());
        entity.setStatus(MaintenanceRequestStatus.COMPLETED);
        requestRepository.save(entity);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("completion_date", completionDate);
        details.put("final_cost", entity.getActualCost());
        auditTrail.log("maintenance_request.completed", "MaintenanceRequest", entity.getId(), details);

        MaintenanceSmsNotifier.CompletionOutcome sms = smsNotifier.workCompleted(entity, entity.getActualCost());
        String message = "Maintenance work completed successfully.";
        if (sms.recipients() > 0) {
            message += sms.failed() == 0
                    ? " Notifications sent to supervisors."
                    : " " + (sms.recipients() - sms.failed()) + " of " + sms.recipients() + " supervisor notifications sent.";
        }
        return new WorkflowResult<>(detail(entity), message);
    }

    private MaintenanceRequest find(Long id) {
        return requestRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request", id));
    }

    private MaintenanceRequestResponseDto detail(MaintenanceRequest entity) {
        return requestMapper.toDetailDto(entity,
                partRequestRepository.findByMaintenanceRequestIdOrderByIdAsc(entity.getId()).stream()
                        .map(partRequestMapper::toDto)
                        .toList(),
                purchaseOrderRepository.findByMaintenanceRequestIdOrderByIdDesc(entity.getId()));
    }

    private static void requireStatus(MaintenanceRequest entity, Set<MaintenanceRequestStatus> allowed, String message) {
        if (!allowed.contains(entity.getStatus())) {
            throw new InvalidStateException(message + " Current status: " + StringUtil.humanize(entity.getStatus().name()) + ".");
        }
    }

    /** ORDER BY urgency (urgent=4 ... low=1), then newest request first. Skipped for the count query. */
    private static Specification<MaintenanceRequest> priorityRanking(boolean descending) {
        return (root, query, cb) -> {
            Class<?> resultType = query.getResultType();
            if (resultType != Long.class && resultType != long.class) {
                Expression<Integer> rank = cb.<Integer>selectCase()
                        .when(cb.equal(root.get("priority"), MaintenanceRequestPriority.URGENT), 4)
                        .when(cb.equal(root.get("priority"), MaintenanceRequestPriority.HIGH), 3)
                        .when(cb.equal(root.get("priority"), MaintenanceRequestPriority.MEDIUM), 2)
                        .otherwise(1);
                query.orderBy(descending ? cb.desc(rank) : cb.asc(rank),
                        cb.desc(root.get("requestedDate")), cb.desc(root.get("id")));
            }
            return null;
        };
    }
}
