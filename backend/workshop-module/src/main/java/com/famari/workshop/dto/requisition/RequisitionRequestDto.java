package com.famari.workshop.dto.requisition;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Create / update a draft requisition list (PHP RequisitionListController@store and @update).
 * jobCardId is required on create and ignored on update (a requisition stays on its job card).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionRequestDto {

    @NotNull(message = "Job card is required", groups = OnCreate.class)
    private Long jobCardId;

    private String description;

    @Valid
    @NotEmpty(message = "Add at least one item")
    @Size(max = 200, message = "A requisition can have at most 200 items")
    @Builder.Default
    private List<RequisitionItemRequestDto> items = new ArrayList<>();

    /** Validation group for create-only rules. */
    public interface OnCreate {
    }
}
