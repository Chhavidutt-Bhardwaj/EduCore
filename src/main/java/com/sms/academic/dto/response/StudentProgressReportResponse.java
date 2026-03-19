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
public class StudentProgressReportResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String academicYear;
    private TermWisePerformanceResponse termWisePerformance;
    private SubjectWisePerformanceResponse subjectWisePerformance;
    private AttendanceSummaryResponse attendanceSummary;
    private List<AssignmentPerformanceResponse> assignmentPerformance;
    private List<String> recommendations;
    private LocalDate generatedDate;
}
