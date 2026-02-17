package com.sms.analytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherEffectivenessResponse {
    private Long teacherId;
    private String teacherName;
    private String department;
    private Double effectivenessScore;
    private Integer rank;
    private Double studentSuccessRate;
    private Double classEngagementScore;
}
