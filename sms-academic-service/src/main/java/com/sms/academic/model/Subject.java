package com.sms.academic.model;

import com.sms.academic.enums.SubjectType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "subjects",
       uniqueConstraints = @UniqueConstraint(columnNames = {"school_id", "subject_code"}),
       indexes = {
           @Index(name = "idx_subject_school", columnList = "school_id"),
           @Index(name = "idx_subject_type", columnList = "subject_type")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subject {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "subject_name", nullable = false)
    private String subjectName;
    
    @Column(name = "subject_code", nullable = false, length = 50)
    private String subjectCode;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "subject_type", length = 50)
    private SubjectType subjectType;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}