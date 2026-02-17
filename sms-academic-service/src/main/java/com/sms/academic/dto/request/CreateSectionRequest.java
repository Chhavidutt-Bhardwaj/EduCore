package com.sms.academic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSectionRequest {
    @NotNull(message = "Grade ID is required")
    private Long gradeId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    @NotBlank(message = "Section name is required")
    private String sectionName;

    @NotBlank(message = "Section code is required")
    private String sectionCode;

    @Min(value = 1, message = "Max students must be at least 1")
    private Integer maxStudents = 40;

    private Long classTeacherId;
    private String roomNumber;
}
