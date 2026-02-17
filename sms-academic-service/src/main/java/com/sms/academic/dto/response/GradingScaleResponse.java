package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// Grading Scale Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradingScaleResponse {
    private Long id;
    private String scaleName;
    private String description;
    private Boolean isDefault;
    private Boolean isActive;
    private List<GradeScaleDetailResponse> gradeDetails;
}
