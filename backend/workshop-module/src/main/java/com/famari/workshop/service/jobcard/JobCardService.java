package com.famari.workshop.service.jobcard;

import com.famari.common.dto.LookupDto;
import com.famari.workshop.dto.jobcard.JobCardCompleteRequestDto;
import com.famari.workshop.dto.jobcard.JobCardDefaultsDto;
import com.famari.workshop.dto.jobcard.JobCardRequestDto;
import com.famari.workshop.dto.jobcard.JobCardResponseDto;
import com.famari.workshop.enums.jobcard.JobCardPriority;
import com.famari.workshop.enums.jobcard.JobCardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Workshop job cards (PHP JobCardController + JobCard model).
 */
public interface JobCardService {

    /** Paged list; PHP index, filterByStatus and filterByVehicle combined into optional filters. */
    Page<JobCardResponseDto> search(String search, JobCardStatus status, JobCardPriority priority,
                                    Long vehicleId, Long assignedToId, Pageable pageable);

    /** Dropdown entries; openOnly keeps job cards that still accept requisitions. */
    List<LookupDto> lookup(boolean openOnly);

    /** Values to pre-fill a new job card raised from a maintenance request (PHP create). */
    JobCardDefaultsDto defaultsFromMaintenanceRequest(Long maintenanceRequestId);

    JobCardResponseDto getById(Long id);

    JobCardResponseDto create(JobCardRequestDto request);

    JobCardResponseDto update(Long id, JobCardRequestDto request);

    void delete(Long id);

    JobCardResponseDto markInProgress(Long id);

    JobCardResponseDto markOnHold(Long id, String reason);

    JobCardResponseDto markCompleted(Long id, JobCardCompleteRequestDto request);
}
