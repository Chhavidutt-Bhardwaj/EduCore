package com.sms.academic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignSubjectToSectionRequest {
    @NotNull(message = "Section ID is required")
    private Long sectionId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Teacher ID is required")
    private Long teacherId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    private Long termId;

    @Min(value = 1, message = "Periods per week must be at least 1")
    private Integer periodsPerWeek;
}
