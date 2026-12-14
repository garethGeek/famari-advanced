package com.famari.workshop.serviceimpl.requisition;

import com.famari.common.audit.AuditTrail;
import com.famari.common.entity.BaseEntity;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.security.LoggedUser;
import com.famari.common.util.DateUtil;
import com.famari.common.util.PageUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.repository.item.InventoryItemRepository;
import com.famari.uaa.entity.user.User;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.workshop.dto.requisition.RequisitionInventoryOptionDto;
import com.famari.workshop.dto.requisition.RequisitionRequestDto;
import com.famari.workshop.dto.requisition.RequisitionResponseDto;
import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.entity.requisition.RequisitionListItem;
import com.famari.workshop.enums.requisition.RequisitionListItemStatus;
import com.famari.workshop.enums.requisition.RequisitionListStatus;
import com.famari.workshop.mapper.requisition.RequisitionMapper;
import com.famari.workshop.repository.jobcard.JobCardRepository;
import com.famari.workshop.repository.requisition.RequisitionListItemRepository;
import com.famari.workshop.repository.requisition.RequisitionListRepository;
import com.famari.workshop.service.requisition.RequisitionService;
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

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequisitionServiceImpl implements RequisitionService {

    private static final String NUMBER_PREFIX = "REQ";
    private static final int NUMBER_PADDING = 4;
    private static final String ACTIVE_INVENTORY_STATUS = "active";

    private final RequisitionListRepository requisitionListRepository;
    private final RequisitionListItemRepository requisitionListItemRepository;
    private final JobCardRepository jobCardRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final UserRepository userRepository;
    private final RequisitionItemBuilder itemBuilder;
    private final RequisitionMapper requisitionMapper;
    private final LoggedUser loggedUser;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<RequisitionResponseDto> search(String search, RequisitionListStatus status, Long jobCardId, Pageable pageable) {
        Specification<RequisitionList> spec = Specification
                .where(SpecificationUtil.<RequisitionList>search(search, "requisitionNumber", "description",
                        "jobCard.jobCardNumber", "jobCard.title"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("jobCard.id", jobCardId));
        Page<RequisitionList> page = requisitionListRepository.findAll(spec, pageable);
        Map<Long, Long> counts = requisitionListItemRepository.itemCountMap(ids(page.getContent()));
        return page.map(r -> requisitionMapper.toListDto(r, counts.getOrDefault(r.getId(), 0L)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RequisitionResponseDto> managerQueue(int page, int size) {
        return queue(RequisitionListStatus.MANAGER_PENDING, PageUtil.of(page, size, "submittedAt", "asc"));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RequisitionResponseDto> headQueue(int page, int size) {
        return queue(RequisitionListStatus.HEAD_PENDING, PageUtil.of(page, size, "managerApprovedAt", "asc"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequisitionInventoryOptionDto> inventoryOptions() {
        Specification<InventoryItem> active = SpecificationUtil.equal("status", ACTIVE_INVENTORY_STATUS);
        return inventoryItemRepository.findAll(active, Sort.by("name")).stream()
                .map(requisitionMapper::toInventoryOption)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RequisitionResponseDto getById(Long id) {
        return toDetail(findDetailed(id));
    }

    @Override
    @Transactional
    public RequisitionResponseDto create(RequisitionRequestDto request) {
        JobCard jobCard = jobCardRepository.findById(request.getJobCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Job card", request.getJobCardId()));
        if (!JobCardWorkflow.acceptsRequisitions(jobCard.getStatus())) {
            throw new InvalidStateException("Cannot create requisition for completed or cancelled job card.");
        }
        RequisitionList requisition = new RequisitionList();
        requisition.setRequisitionNumber(nextRequisitionNumber());
        requisition.setJobCard(jobCard);
        requisition.setCreatedByUser(currentUser());
        requisition.setStatus(RequisitionListStatus.DRAFT);
        requisition.setDescription(StringUtil.trimToNull(request.getDescription()));
        replaceItems(requisition, request);
        requisitionListRepository.saveAndFlush(requisition);

        auditTrail.log("requisition.created", "RequisitionList", requisition.getId(), summary(requisition));
        return toDetail(requisition);
    }

    @Override
    @Transactional
    public RequisitionResponseDto update(Long id, RequisitionRequestDto request) {
        RequisitionList requisition = findDetailed(id);
        if (!RequisitionWorkflow.isEditable(requisition.getStatus())) {
            throw new InvalidStateException("Cannot update a requisition that has been submitted.");
        }
        requisition.setDescription(StringUtil.trimToNull(request.getDescription()));
        replaceItems(requisition, request);
        requisitionListRepository.saveAndFlush(requisition);

        auditTrail.log("requisition.updated", "RequisitionList", requisition.getId(), summary(requisition));
        return toDetail(requisition);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        RequisitionList requisition = find(id);
        if (!RequisitionWorkflow.isDeletable(requisition.getStatus())) {
            throw new InvalidStateException("Only draft requisitions can be deleted.");
        }
        auditTrail.log("requisition.deleted", "RequisitionList", requisition.getId(), summary(requisition));
        requisitionListRepository.delete(requisition);
    }

    @Override
    @Transactional
    public RequisitionResponseDto submit(Long id) {
        RequisitionList requisition = findDetailed(id);
        if (!RequisitionWorkflow.canSubmit(requisition.getStatus(), requisition.getItems().size())) {
            throw new InvalidStateException("Requisition must have items and be in draft status to submit.");
        }
        requisition.setStatus(RequisitionListStatus.MANAGER_PENDING);
        requisition.setSubmittedAt(DateUtil.now());
        return saveAndAudit(requisition, "requisition.submitted", RequisitionListStatus.DRAFT, null);
    }

    @Override
    @Transactional
    public RequisitionResponseDto approveByManager(Long id, String remarks) {
        RequisitionList requisition = findDetailed(id);
        requireManagerPending(requisition);
        requisition.setStatus(RequisitionListStatus.HEAD_PENDING);
        requisition.setManagerApprovedBy(currentUser());
        requisition.setManagerApprovedAt(DateUtil.now());
        requisition.setManagerRemarks(StringUtil.trimToNull(remarks));
        return saveAndAudit(requisition, "requisition.manager_approved", RequisitionListStatus.MANAGER_PENDING, remarks);
    }

    @Override
    @Transactional
    public RequisitionResponseDto rejectByManager(Long id, String remarks) {
        RequisitionList requisition = findDetailed(id);
        requireManagerPending(requisition);
        String text = rejectRemarks(remarks);
        requisition.setStatus(RequisitionListStatus.MANAGER_REJECTED);
        requisition.setManagerApprovedBy(currentUser());
        requisition.setManagerRejectedAt(DateUtil.now());
        requisition.setManagerRemarks(text);
        RequisitionWorkflow.setItemStatus(requisition, null, RequisitionListItemStatus.REJECTED);
        return saveAndAudit(requisition, "requisition.manager_rejected", RequisitionListStatus.MANAGER_PENDING, text);
    }

    @Override
    @Transactional
    public RequisitionResponseDto approveByHead(Long id, String remarks) {
        RequisitionList requisition = findDetailed(id);
        requireHeadPending(requisition);
        requisition.setStatus(RequisitionListStatus.APPROVED);
        requisition.setHeadApprovedBy(currentUser());
        requisition.setHeadApprovedAt(DateUtil.now());
        requisition.setHeadRemarks(StringUtil.trimToNull(remarks));
        RequisitionWorkflow.setItemStatus(requisition, null, RequisitionListItemStatus.APPROVED);
        return saveAndAudit(requisition, "requisition.head_approved", RequisitionListStatus.HEAD_PENDING, remarks);
    }

    @Override
    @Transactional
    public RequisitionResponseDto rejectByHead(Long id, String remarks) {
        RequisitionList requisition = findDetailed(id);
        requireHeadPending(requisition);
        String text = rejectRemarks(remarks);
        requisition.setStatus(RequisitionListStatus.HEAD_REJECTED);
        requisition.setHeadApprovedBy(currentUser());
        requisition.setHeadRejectedAt(DateUtil.now());
        requisition.setHeadRemarks(text);
        RequisitionWorkflow.setItemStatus(requisition, null, RequisitionListItemStatus.REJECTED);
        return saveAndAudit(requisition, "requisition.head_rejected", RequisitionListStatus.HEAD_PENDING, text);
    }

    @Override
    @Transactional
    public RequisitionResponseDto complete(Long id) {
        RequisitionList requisition = findDetailed(id);
        if (!RequisitionWorkflow.canComplete(requisition.getStatus())) {
            throw new InvalidStateException("Only approved requisitions can be marked as completed.");
        }
        RequisitionWorkflow.complete(requisition, DateUtil.now());
        return saveAndAudit(requisition, "requisition.completed", RequisitionListStatus.APPROVED, null);
    }

    // ------------------------------------------------------------------ helpers

    private Page<RequisitionResponseDto> queue(RequisitionListStatus status, Pageable pageable) {
        Page<RequisitionList> page = requisitionListRepository.findByStatus(status, pageable);
        Map<Long, List<RequisitionListItem>> itemsByRequisition = page.isEmpty()
                ? Map.of()
                : requisitionListItemRepository.findByRequisitionListIdInOrderByIdAsc(ids(page.getContent())).stream()
                        .collect(Collectors.groupingBy(i -> i.getRequisitionList().getId()));
        return page.map(r -> requisitionMapper.toDetailDto(r, itemsByRequisition.getOrDefault(r.getId(), List.of())));
    }

    /** Replaces all lines with the request lines and recomputes the total (PHP store/update). */
    private void replaceItems(RequisitionList requisition, RequisitionRequestDto request) {
        List<RequisitionListItem> items = itemBuilder.build(request.getItems());
        requisition.getItems().clear();
        for (RequisitionListItem item : items) {
            item.setRequisitionList(requisition);
            requisition.getItems().add(item);
        }
        requisition.setTotalAmount(itemBuilder.total(items));
    }

    private RequisitionResponseDto saveAndAudit(RequisitionList requisition, String action,
                                                RequisitionListStatus previous, String remarks) {
        requisitionListRepository.saveAndFlush(requisition);
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("status", requisition.getStatus());
        after.put("remarks", StringUtil.trimToNull(remarks));
        auditTrail.logChange(action, "RequisitionList", requisition.getId(), Map.of("status", previous), after);
        return toDetail(requisition);
    }

    private void requireManagerPending(RequisitionList requisition) {
        if (!RequisitionWorkflow.canManagerDecide(requisition.getStatus())) {
            throw new InvalidStateException("Requisition is not pending manager approval.");
        }
    }

    private void requireHeadPending(RequisitionList requisition) {
        if (!RequisitionWorkflow.canHeadDecide(requisition.getStatus())) {
            throw new InvalidStateException("Requisition is not pending head approval.");
        }
    }

    private static String rejectRemarks(String remarks) {
        String text = StringUtil.trimToNull(remarks);
        return text == null ? RequisitionWorkflow.DEFAULT_REJECT_REMARKS : text;
    }

    private RequisitionList find(Long id) {
        return requisitionListRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Requisition", id));
    }

    private RequisitionList findDetailed(Long id) {
        return requisitionListRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition", id));
    }

    private RequisitionResponseDto toDetail(RequisitionList requisition) {
        List<RequisitionListItem> items = requisition.getItems().stream()
                .sorted(Comparator.comparing(BaseEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return requisitionMapper.toDetailDto(requisition, items);
    }

    private User currentUser() {
        Long userId = loggedUser.require().id();
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    /** PHP RequisitionList::generateRequisitionNumber(): REQ + yyyyMMdd + 4-digit daily sequence. */
    private String nextRequisitionNumber() {
        String prefix = NUMBER_PREFIX + DateUtil.today().format(DateUtil.YYYYMMDD);
        String last = requisitionListRepository.findTopByRequisitionNumberStartingWithOrderByRequisitionNumberDesc(prefix)
                .map(RequisitionList::getRequisitionNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, NUMBER_PADDING);
    }

    private static List<Long> ids(List<RequisitionList> requisitions) {
        return requisitions.stream().map(BaseEntity::getId).toList();
    }

    private static Map<String, Object> summary(RequisitionList requisition) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("requisition_number", requisition.getRequisitionNumber());
        details.put("job_card_id", requisition.getJobCard() == null ? null : requisition.getJobCard().getId());
        details.put("status", requisition.getStatus());
        details.put("items", requisition.getItems().size());
        details.put("total_amount", requisition.getTotalAmount());
        return details;
    }
}
