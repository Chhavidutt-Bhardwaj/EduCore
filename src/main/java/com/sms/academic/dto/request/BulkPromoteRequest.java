package com.sms.academic.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BulkPromoteRequest {

    @NotNull(message = "Current section ID is required")
    private Long fromSectionId;

    @NotNull(message = "To section ID is required (next grade section)")
    private Long toSectionId;

    @NotNull(message = "Current academic year ID is required")
    private Long fromAcademicYearId;

    @NotNull(message = "Next academic year ID is required")
    private Long toAcademicYearId;

    @NotNull(message = "Exam ID is required for eligibility check")
    private Long examId;

    /**
     * Minimum attendance percentage required for promotion.
     * Default 75%.
     */
    private Double minAttendancePercentage = 75.0;

    /**
     * Minimum subjects a student must pass. Default: all subjects.
     * Set to -1 to skip subject check.
     */
    private Integer minSubjectsToPass = -1;

    /**
     * Optional: explicitly detained student IDs (overrides auto logic).
     */
    private List<Long> detainedStudentIds = List.of();

    /**
     * If true, skips eligibility check and promotes all students.
     */
    private Boolean forcePromoteAll = false;

    private String remarks;
}