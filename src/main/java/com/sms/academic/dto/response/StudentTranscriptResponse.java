package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentTranscriptResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private LocalDate dateOfBirth;
    private LocalDate admissionDate;
    private String currentStatus;
    private List<AcademicYearSummaryResponse> academicHistory;
    private Double cumulativeGPA;
    private Double cumulativeAttendance;
    private Integer totalYears;
    private LocalDate generatedDate;
}
