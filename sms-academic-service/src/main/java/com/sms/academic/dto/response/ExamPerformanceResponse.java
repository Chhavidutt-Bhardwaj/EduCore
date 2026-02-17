package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamPerformanceResponse {
    private Long examId;
    private String examName;
    private String examType;
    private String academicYear;
    private String termName;
    private LocalDate examDate;
    private BigDecimal totalMarks;
    private BigDecimal marksObtained;
    private Double percentage;
    private String overallGrade;
    private Integer rank;
    private Integer totalStudents;
    private List<SubjectMark> subjectMarks;
}
