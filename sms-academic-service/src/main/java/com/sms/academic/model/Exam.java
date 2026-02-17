package com.sms.academic.model;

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
@Table(name = "exams",
       indexes = {
           @Index(name = "idx_exam_school", columnList = "school_id"),
           @Index(name = "idx_exam_type", columnList = "exam_type_id"),
           @Index(name = "idx_exam_academic_year", columnList = "academic_year_id"),
           @Index(name = "idx_exam_term", columnList = "term_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "exam_type_id", nullable = false)
    private Long examTypeId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "term_id")
    private Long termId;
    
    @Column(name = "exam_name", nullable = false)
    private String examName;
    
    @Column(name = "exam_code", length = 50)
    private String examCode;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "grading_scale_id")
    private Long gradingScaleId;
    
    @Column(name = "result_publish_date")
    private LocalDate resultPublishDate;
    
    @Column(name = "is_published")
    private Boolean isPublished = false;
    
    @Column(columnDefinition = "TEXT")
    private String remarks;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}