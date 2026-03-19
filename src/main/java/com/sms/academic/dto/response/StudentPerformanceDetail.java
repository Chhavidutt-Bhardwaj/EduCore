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
public class StudentPerformanceDetail {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private Double marksObtained;
    private Double totalMarks;
    private Double percentage;
    private String grade;
    private Boolean passed;
}
