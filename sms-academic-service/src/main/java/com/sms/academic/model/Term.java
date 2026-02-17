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
@Table(name = "terms",
       uniqueConstraints = @UniqueConstraint(columnNames = {"school_id", "academic_year_id", "term_number"}),
       indexes = {
           @Index(name = "idx_term_school", columnList = "school_id"),
           @Index(name = "idx_term_academic_year", columnList = "academic_year_id"),
           @Index(name = "idx_term_current", columnList = "is_current")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Term {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId;
    
    @Column(name = "term_name", nullable = false)
    private String termName;
    
    @Column(name = "term_number", nullable = false)
    private Integer termNumber;
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "is_current")
    private Boolean isCurrent = false;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}