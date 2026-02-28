package com.sms.academic.client.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class StudentEnrollmentHistoryDto {
    private Long studentId;
    private List<EnrollmentRecord> enrollments;

    @Data
    public static class EnrollmentRecord {
        private Long id;
        private Long sectionId;
        private Long academicYearId;
        private String rollNumber;
        private LocalDate enrollmentDate;
        private String enrollmentStatus; // ACTIVE, PROMOTED, DETAINED, WITHDRAWN
        private String promotionStatus;
        private Boolean isActive;
    }
}