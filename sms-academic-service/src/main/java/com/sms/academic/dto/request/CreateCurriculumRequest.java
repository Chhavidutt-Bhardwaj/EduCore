package com.sms.academic.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// Curriculum DTOs
@Data
public class CreateCurriculumRequest {
    @NotNull(message = "Grade subject ID is required")
    private Long gradeSubjectId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    private Long termId;

    @NotBlank(message = "Chapter name is required")
    private String chapterName;

    @Min(value = 1, message = "Chapter number must be at least 1")
    private Integer chapterNumber;

    private String description;
    private String learningObjectives;

    @Min(value = 0, message = "Teaching hours cannot be negative")
    private Integer teachingHours;

    @Min(value = 1, message = "Sequence order must be at least 1")
    private Integer sequenceOrder;
}
