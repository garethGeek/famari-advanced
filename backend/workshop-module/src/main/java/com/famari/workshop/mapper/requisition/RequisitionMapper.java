package com.famari.workshop.mapper.requisition;

import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.uaa.entity.user.User;
import com.famari.workshop.dto.requisition.RequisitionApprovalProgressDto;
import com.famari.workshop.dto.requisition.RequisitionInventoryOptionDto;
import com.famari.workshop.dto.requisition.RequisitionItemResponseDto;
import com.famari.workshop.dto.requisition.RequisitionResponseDto;
import com.famari.workshop.entity.jobcard.JobCard;
import com.famari.workshop.entity.requisition.RequisitionList;
import com.famari.workshop.entity.requisition.RequisitionListItem;
import com.famari.workshop.mapper.jobcard.JobCardMapper;
import com.famari.workshop.util.requisition.RequisitionWorkflow;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * RequisitionList entity -> DTOs. Call inside a transaction (relations are lazy).
 */
@Component
public class RequisitionMapper {

    /** List row: no items, only their number. */
    public RequisitionResponseDto toListDto(RequisitionList requisition, long itemCount) {
        return base(requisition, itemCount, null);
    }

    /** Detail / queue card: with the items. */
    public RequisitionResponseDto toDetailDto(RequisitionList requisition, List<RequisitionListItem> items) {
        return base(requisition, items.size(), items.stream().map(this::toItemDto).toList());
    }

    public RequisitionItemResponseDto toItemDto(RequisitionListItem item) {
        InventoryItem inventoryItem = item.getInventoryItem();
        return RequisitionItemResponseDto.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .description(item.getDescription())
                .itemType(item.getItemType())
                .inventoryItemId(inventoryItem == null ? null : inventoryItem.getId())
                .quantity(item.getQuantity())
                .unit(item.getUnit())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .remarks(item.getRemarks())
                .status(item.getStatus())
                .build();
    }

    public RequisitionInventoryOptionDto toInventoryOption(InventoryItem item) {
        return RequisitionInventoryOptionDto.builder()
                .id(item.getId())
                .name(item.getName())
                .sku(item.getSku())
                .category(item.getCategory())
                .unitPrice(item.getUnitPrice())
                .unitOfMeasure(item.getUnitOfMeasure())
                .quantityInStock(item.getQuantityInStock())
                .build();
    }

    /** PHP RequisitionList::getApprovalProgress(). */
    public RequisitionApprovalProgressDto approvalProgress(RequisitionList requisition) {
        boolean submitted = requisition.getSubmittedAt() != null;
        boolean managerApproved = requisition.getManagerApprovedAt() != null;
        boolean headApproved = requisition.getHeadApprovedAt() != null;
        int approved = (submitted ? 1 : 0) + (managerApproved ? 1 : 0) + (headApproved ? 1 : 0);
        int total = 3;
        return RequisitionApprovalProgressDto.builder()
                .approved(approved)
                .total(total)
                .percentage(Math.round(approved * 10000.0 / total) / 100.0)
                .submitted(submitted)
                .managerApproved(managerApproved)
                .headApproved(headApproved)
                .build();
    }

    private RequisitionResponseDto base(RequisitionList requisition, long itemCount, List<RequisitionItemResponseDto> items) {
        JobCard jobCard = requisition.getJobCard();
        Vehicle vehicle = jobCard == null ? null : jobCard.getVehicle();
        User creator = requisition.getCreatedByUser();
        User manager = requisition.getManagerApprovedBy();
        User head = requisition.getHeadApprovedBy();
        return RequisitionResponseDto.builder()
                .id(requisition.getId())
                .requisitionNumber(requisition.getRequisitionNumber())
                .jobCardId(jobCard == null ? null : jobCard.getId())
                .jobCardNumber(jobCard == null ? null : jobCard.getJobCardNumber())
                .jobCardTitle(jobCard == null ? null : jobCard.getTitle())
                .jobCardStatus(jobCard == null ? null : jobCard.getStatus())
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleName(JobCardMapper.vehicleName(vehicle))
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .createdByUserId(creator == null ? null : creator.getId())
                .createdByUserName(creator == null ? null : creator.getName())
                .managerApprovedById(manager == null ? null : manager.getId())
                .managerApprovedByName(manager == null ? null : manager.getName())
                .headApprovedById(head == null ? null : head.getId())
                .headApprovedByName(head == null ? null : head.getName())
                .status(requisition.getStatus())
                .totalAmount(requisition.getTotalAmount())
                .description(requisition.getDescription())
                .reason(requisition.getReason())
                .managerRemarks(requisition.getManagerRemarks())
                .headRemarks(requisition.getHeadRemarks())
                .submittedAt(requisition.getSubmittedAt())
                .managerApprovedAt(requisition.getManagerApprovedAt())
                .managerRejectedAt(requisition.getManagerRejectedAt())
                .headApprovedAt(requisition.getHeadApprovedAt())
                .headRejectedAt(requisition.getHeadRejectedAt())
                .completedAt(requisition.getCompletedAt())
                .createdAt(requisition.getCreatedAt())
                .updatedAt(requisition.getUpdatedAt())
                .itemCount(itemCount)
                .items(items)
                .approvalProgress(approvalProgress(requisition))
                .canEdit(RequisitionWorkflow.isEditable(requisition.getStatus()))
                .canDelete(RequisitionWorkflow.isDeletable(requisition.getStatus()))
                .canSubmit(RequisitionWorkflow.canSubmit(requisition.getStatus(), itemCount))
                .canManagerDecide(RequisitionWorkflow.canManagerDecide(requisition.getStatus()))
                .canHeadDecide(RequisitionWorkflow.canHeadDecide(requisition.getStatus()))
                .canComplete(RequisitionWorkflow.canComplete(requisition.getStatus()))
                .build();
    }
}
