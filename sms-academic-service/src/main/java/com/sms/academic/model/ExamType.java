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
@Table(name = "exam_types",
       uniqueConstraints = @UniqueConstraint(columnNames = {"school_id", "exam_code"}),
       indexes = {
           @Index(name = "idx_exam_type_school", columnList = "school_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamType {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "exam_type_name", nullable = false)
    private String examTypeName;
    
    @Column(name = "exam_code", nullable = false, length = 50)
    private String examCode;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal weightage;
    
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