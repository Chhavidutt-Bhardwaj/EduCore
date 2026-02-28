package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentStatisticsResponse {
    
    private Long totalStudents;
    private Long activeStudents;
    private Long inactiveStudents;
    private Long transferredStudents;
    private Long graduatedStudents;
    private Long maleStudents;
    private Long femaleStudents;
    private Long newAdmissionsThisYear;
    private Map<String, Long> gradeWiseCount;
    private Map<String, Long> categoryWiseCount;
}