package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "curriculum",
       indexes = {
           @Index(name = "idx_curriculum_school", columnList = "school_id"),
           @Index(name = "idx_curriculum_grade_subject", columnList = "grade_subject_id"),
           @Index(name = "idx_curriculum_academic_year", columnList = "academic_year_id"),
           @Index(name = "idx_curriculum_sequence", columnList = "sequence_order")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Curriculum {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "grade_subject_id", nullable = false)
    private Long gradeSubjectId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "term_id")
    private Long termId;
    
    @Column(name = "chapter_name", nullable = false)
    private String chapterName;
    
    @Column(name = "chapter_number")
    private Integer chapterNumber;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "learning_objectives", columnDefinition = "TEXT")
    private String learningObjectives;
    
    @Column(name = "teaching_hours")
    private Integer teachingHours;
    
    @Column(name = "sequence_order", nullable = false)
    private Integer sequenceOrder;
    
    @Column(name = "is_completed")
    private Boolean isCompleted = false;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}