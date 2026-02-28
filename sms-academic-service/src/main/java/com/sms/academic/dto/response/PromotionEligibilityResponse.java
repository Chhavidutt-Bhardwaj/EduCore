package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionEligibilityResponse {
    private Long sectionId;
    private String sectionName;
    private String gradeName;
    private String academicYear;
    private int totalStudents;
    private int eligibleCount;
    private int ineligibleCount;
    private List<StudentEligibility> students;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentEligibility {
        private Long studentId;
        private String studentName;
        private String admissionNumber;
        private Double examPercentage;
        private Double attendancePercentage;
        private Integer subjectsPassed;
        private Integer totalSubjects;
        private Boolean isEligible;
        private List<String> failureReasons; // e.g., "Failed in Math", "Attendance below 75%"
    }
}