package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicYearSummaryResponse {
    private Long academicYearId;
    private String academicYear;
    private String gradeName;
    private String sectionName;
    private Double overallPercentage;
    private Double overallGPA;
    private String overallGrade;
    private Double attendancePercentage;
    private Integer totalExams;
    private String enrollmentStatus;
    private String promotionStatus;
}
