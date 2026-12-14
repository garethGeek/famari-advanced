package com.famari.workshop.dto.requisition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** PHP RequisitionList::getApprovalProgress(): submitted, manager approved, head approved. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionApprovalProgressDto {

    private int approved;
    private int total;
    private double percentage;
    private boolean submitted;
    private boolean managerApproved;
    private boolean headApproved;
}
