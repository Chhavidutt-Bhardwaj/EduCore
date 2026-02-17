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
public class ExamResponse {
    private Long id;
    private String examName;
    private String examCode;
    private String examTypeName;
    private String academicYear;
    private String termName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate resultPublishDate;
    private Boolean isPublished;
    private String gradingScaleName;
    private Integer totalSchedules;
    private String remarks;
}
