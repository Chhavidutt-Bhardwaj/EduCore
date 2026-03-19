package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_exam_marks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"exam_schedule_id", "student_id"}),
       indexes = {
           @Index(name = "idx_student_exam_mark_school", columnList = "school_id"),
           @Index(name = "idx_student_exam_mark_schedule", columnList = "exam_schedule_id"),
           @Index(name = "idx_student_exam_mark_student", columnList = "student_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentExamMark {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "exam_schedule_id", nullable = false)
    private Long examScheduleId;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "marks_obtained", precision = 10, scale = 2)
    private BigDecimal marksObtained;
    
    @Column(name = "total_marks", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalMarks;
    
    @Column(name = "grade_letter", length = 10)
    private String gradeLetter;
    
    @Column(name = "grade_point", precision = 4, scale = 2)
    private BigDecimal gradePoint;
    
    @Column(name = "is_absent")
    private Boolean isAbsent = false;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @Column(name = "entered_by")
    private Long enteredBy;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}