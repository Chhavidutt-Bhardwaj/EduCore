package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermResponse {
    private Long id;
    private String termName;
    private Integer termNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private Long academicYearId;
    private String academicYearName;
}
