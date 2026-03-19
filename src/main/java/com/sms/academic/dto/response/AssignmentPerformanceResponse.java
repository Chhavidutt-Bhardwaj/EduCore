package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentPerformanceResponse {
    private String subjectName;
    private Integer totalAssignments;
    private Integer submittedAssignments;
    private Integer gradedAssignments;
    private Integer lateSubmissions;
    private Double averageScore;
    private Double submissionRate;
}
