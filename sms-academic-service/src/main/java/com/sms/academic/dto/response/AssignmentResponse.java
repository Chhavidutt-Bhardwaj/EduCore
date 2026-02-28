package com.sms.academic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Assignment Response DTOs
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    private Long id;
    private String title;
    private String description;
    private String subjectName;
    private String sectionName;
    private String gradeName;
    private String teacherName;
    private LocalDate assignmentDate;
    private LocalDate dueDate;
    private BigDecimal maxMarks;
    private String attachmentUrl;
    private Integer totalStudents;
    private Integer totalSubmissions;
    private Integer gradedSubmissions;
    private Integer pendingSubmissions;
    private Integer lateCount;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
