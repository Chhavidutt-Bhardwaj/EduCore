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
public class StudentRankingResponse {
    private Long studentId;
    private String studentName;
    private Long examId;
    private String examName;
    private Integer rank;
    private Integer totalStudents;
    private BigDecimal totalMarks;
    private Double percentile;
    private List<StudentRankInfo> topStudents;
}
