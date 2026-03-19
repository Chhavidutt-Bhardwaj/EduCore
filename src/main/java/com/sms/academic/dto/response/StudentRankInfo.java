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
public class StudentRankInfo {
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private BigDecimal totalMarks;
}
