package com.sms.student.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_enrollments",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "academic_year_id"}),
       indexes = {
           @Index(name = "idx_enrollment_school", columnList = "school_id"),
           @Index(name = "idx_enrollment_student", columnList = "student_id"),
           @Index(name = "idx_enrollment_section", columnList = "section_id"),
           @Index(name = "idx_enrollment_year", columnList = "academic_year_id"),
           @Index(name = "idx_enrollment_current", columnList = "is_current")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentEnrollment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;

    @Column(name = "grade_id", nullable = false)
    private Long gradeId;
    
    @Column(name = "section_id", nullable = false)
    private Long sectionId;
    
    @Column(name = "roll_number", length = 50)
    private String rollNumber;
    
    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;
    
    @Column(name = "is_current")
    private Boolean isCurrent = true;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}