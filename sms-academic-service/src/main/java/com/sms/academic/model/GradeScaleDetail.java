package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "grade_scale_details",
       indexes = {
           @Index(name = "idx_grade_scale_detail_scale", columnList = "grading_scale_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeScaleDetail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "grading_scale_id", nullable = false)
    private Long gradingScaleId;
    
    @Column(name = "grade_letter", nullable = false, length = 10)
    private String gradeLetter;
    
    @Column(name = "min_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal minPercentage;
    
    @Column(name = "max_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxPercentage;
    
    @Column(name = "grade_point", precision = 4, scale = 2)
    private BigDecimal gradePoint;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "sequence_order", nullable = false)
    private Integer sequenceOrder;
}