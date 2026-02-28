package com.sms.academic.client.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class StudentEnrollmentDto {
    private Long id;
    private Long studentId;
    private Long sectionId;
    private Long academicYearId;
    private String rollNumber;
    private LocalDate enrollmentDate;
    private String enrollmentStatus; // ACTIVE, PROMOTED, DETAINED, WITHDRAWN
    private String promotionStatus;
    private Boolean isActive;
    private String remarks;
}