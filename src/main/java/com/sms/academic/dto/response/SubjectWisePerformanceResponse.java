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
public class SubjectWisePerformanceResponse {
    private Long studentId;
    private String studentName;
    private String academicYear;
    private List<SubjectPerformance> subjectPerformances;
    private String bestSubject;
    private String worstSubject;
}
