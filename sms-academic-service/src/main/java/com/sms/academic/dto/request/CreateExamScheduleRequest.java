package com.sms.academic.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateExamScheduleRequest {
    @NotNull(message = "Exam ID is required")
    private Long examId;

    @NotNull(message = "Section subject ID is required")
    private Long sectionSubjectId;

    @NotNull(message = "Exam date is required")
    private LocalDate examDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotNull(message = "Total marks is required")
    @DecimalMin(value = "0.0", message = "Total marks cannot be negative")
    private BigDecimal totalMarks;

    @NotNull(message = "Passing marks is required")
    @DecimalMin(value = "0.0", message = "Passing marks cannot be negative")
    private BigDecimal passingMarks;

    private String roomNumber;
    private Long invigilatorId;
    private String instructions;
}
