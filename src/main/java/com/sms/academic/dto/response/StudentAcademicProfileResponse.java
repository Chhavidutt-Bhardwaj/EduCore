package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

// Student Academic History Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAcademicProfileResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String currentGrade;
    private String currentSection;
    private String currentAcademicYear;
    private BigDecimal overallGPA;
    private BigDecimal overallAttendancePercentage;
    private Integer totalExamsAppeared;
    private Integer totalAssignmentsSubmitted;
    private List<AcademicYearSummaryResponse> academicYearSummaries;
    private List<String> strengths;
    private List<String> areasOfImprovement;
}
