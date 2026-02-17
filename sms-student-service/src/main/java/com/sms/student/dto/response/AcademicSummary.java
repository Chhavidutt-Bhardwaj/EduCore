package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicSummary {
    private Double overallAttendancePercentage;
    private Double currentTermAttendance;
    private Integer totalAbsentDays;
    private String overallGrade;
    private Double averageMarks;
    private Integer totalAchievements;
}
