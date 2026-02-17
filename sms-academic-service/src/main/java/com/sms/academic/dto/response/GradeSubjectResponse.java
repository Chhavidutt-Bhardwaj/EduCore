package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeSubjectResponse {
    private Long id;
    private String gradeName;
    private String subjectName;
    private String academicYear;
    private Boolean isMandatory;
    private Integer creditHours;
    private Integer totalMarks;
    private Integer passingMarks;
}
