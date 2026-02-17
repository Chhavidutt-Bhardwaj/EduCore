package com.sms.student.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {
    private StudentResponse student;
    private List<EnrollmentResponse> enrollmentHistory;
    private List<StudentDocumentResponse> documents;
    private AcademicSummary academicSummary;
}
