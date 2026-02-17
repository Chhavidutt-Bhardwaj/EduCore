package com.sms.student.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EnrollStudentRequest {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Section ID is required")
    private Long sectionId;

    @NotNull(message = "Academic year ID is required")
    private Long academicYearId;

    private String rollNumber;

    @NotNull(message = "Enrollment date is required")
    private LocalDate enrollmentDate;
}
