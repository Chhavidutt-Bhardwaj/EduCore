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
public class SubjectMark {
    private String subjectName;
    private BigDecimal totalMarks;
    private BigDecimal marksObtained;
    private Double percentage;
    private String grade;
}
