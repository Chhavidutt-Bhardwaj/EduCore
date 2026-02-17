package com.sms.academic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignSubjectToGradeRequest {
    @NotNull(message = "Grade ID is required")
    private Long gradeId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    private Boolean isMandatory = true;

    @Min(value = 0, message = "Credit hours cannot be negative")
    private Integer creditHours;

    @Min(value = 0, message = "Total marks cannot be negative")
    private Integer totalMarks = 100;

    @Min(value = 0, message = "Passing marks cannot be negative")
    private Integer passingMarks = 40;
}
