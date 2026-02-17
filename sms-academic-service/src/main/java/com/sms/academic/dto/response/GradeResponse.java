package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Grade & Section Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeResponse {
    private Long id;
    private String gradeName;
    private String gradeCode;
    private Integer gradeOrder;
    private String description;
    private Integer totalSections;
    private Integer totalStudents;
    private Boolean isActive;
}
