package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateExamRequest {
    @NotNull(message = "Exam type ID is required")
    private Long examTypeId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    private Long termId;

    @NotBlank(message = "Exam name is required")
    private String examName;

    private String examCode;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private Long gradingScaleId;
    private LocalDate resultPublishDate;
    private String remarks;
}
