package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectPerformance {
    private String subjectName;
    private Integer totalExams;
    private Double averagePercentage;
    private Double highestMarks;
    private Double lowestMarks;
    private String grade;
    private String trend; // IMPROVING, DECLINING, STABLE
}
