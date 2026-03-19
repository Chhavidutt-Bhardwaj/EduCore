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
@Table(name = "sections",
       uniqueConstraints = @UniqueConstraint(columnNames = {"school_id", "grade_id", "academic_year_id", "section_code"}),
       indexes = {
           @Index(name = "idx_section_school", columnList = "school_id"),
           @Index(name = "idx_section_grade", columnList = "grade_id"),
           @Index(name = "idx_section_academic_year", columnList = "academic_year_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Section {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "grade_id", nullable = false)
    private Long gradeId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "section_name", nullable = false, length = 50)
    private String sectionName;
    
    @Column(name = "section_code", nullable = false, length = 50)
    private String sectionCode;
    
    @Column(name = "max_students")
    private Integer maxStudents = 40;
    
    @Column(name = "current_strength")
    private Integer currentStrength = 0;
    
    @Column(name = "class_teacher_id")
    private Long classTeacherId;
    
    @Column(name = "room_number", length = 50)
    private String roomNumber;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}