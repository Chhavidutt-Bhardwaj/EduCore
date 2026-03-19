package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectMarkDetail {
    private String subjectName;
    private String subjectCode;
    private BigDecimal totalMarks;
    private BigDecimal marksObtained;
    private BigDecimal passingMarks;
    private Double percentage;
    private String grade;
    private BigDecimal gradePoint;
    private String teacherName;
    private String remarks;
    private Boolean isAbsent;
    private Boolean passed;
}
