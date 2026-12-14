package com.famari.hr.dto.zkteco;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Optional date range of an attendance pull (PHP sync modal). Default: the last 30 days. */
@Getter
@Setter
@NoArgsConstructor
public class AttendanceSyncRequestDto {

    private LocalDate startDate;
    private LocalDate endDate;
}
