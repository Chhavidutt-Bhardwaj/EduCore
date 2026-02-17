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
@Table(name = "section_subjects",
       uniqueConstraints = @UniqueConstraint(columnNames = {"section_id", "subject_id", "academic_year_id"}),
       indexes = {
           @Index(name = "idx_section_subject_school", columnList = "school_id"),
           @Index(name = "idx_section_subject_section", columnList = "section_id"),
           @Index(name = "idx_section_subject_subject", columnList = "subject_id"),
           @Index(name = "idx_section_subject_teacher", columnList = "teacher_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SectionSubject {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "section_id", nullable = false)
    private Long sectionId;
    
    @Column(name = "subject_id", nullable = false)
    private Long subjectId;
    
    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "term_id")
    private Long termId;
    
    @Column(name = "periods_per_week")
    private Integer periodsPerWeek;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}