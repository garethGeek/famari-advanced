package com.famari.workshop.dto.jobcard;

import com.famari.workshop.enums.requisition.RequisitionListStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One row of the "Requisition Lists" table on the job card detail. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCardRequisitionSummaryDto {

    private Long id;
    private String requisitionNumber;
    private long itemCount;
    private BigDecimal totalAmount;
    private RequisitionListStatus status;
    private LocalDateTime createdAt;
}
