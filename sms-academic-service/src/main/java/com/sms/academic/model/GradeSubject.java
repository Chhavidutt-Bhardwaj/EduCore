package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "grade_subjects",
       uniqueConstraints = @UniqueConstraint(columnNames = {"school_id", "grade_id", "subject_id", "academic_year_id"}),
       indexes = {
           @Index(name = "idx_grade_subject_school", columnList = "school_id"),
           @Index(name = "idx_grade_subject_grade", columnList = "grade_id"),
           @Index(name = "idx_grade_subject_subject", columnList = "subject_id"),
           @Index(name = "idx_grade_subject_year", columnList = "academic_year_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeSubject {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "grade_id", nullable = false)
    private Long gradeId;
    
    @Column(name = "subject_id", nullable = false)
    private Long subjectId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "is_mandatory")
    private Boolean isMandatory = true;
    
    @Column(name = "credit_hours")
    private Integer creditHours;
    
    @Column(name = "total_marks")
    private Integer totalMarks = 100;
    
    @Column(name = "passing_marks")
    private Integer passingMarks = 40;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}