package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentReportCardResponse {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String rollNumber;
    private String gradeName;
    private String sectionName;
    private String academicYear;
    private String examName;
    private List<SubjectMarkDetail> subjects;
    private BigDecimal totalMarks;
    private BigDecimal marksObtained;
    private Double percentage;
    private String overallGrade;
    private BigDecimal overallGPA;
    private String result; // PASS/FAIL
    private Integer rank;
    private Integer totalStudents;
    private String classTeacherRemarks;
    private String principalRemarks;
}
