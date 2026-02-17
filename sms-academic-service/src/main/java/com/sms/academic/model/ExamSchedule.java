package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "exam_schedules",
       indexes = {
           @Index(name = "idx_exam_schedule_school", columnList = "school_id"),
           @Index(name = "idx_exam_schedule_exam", columnList = "exam_id"),
           @Index(name = "idx_exam_schedule_section_subject", columnList = "section_subject_id"),
           @Index(name = "idx_exam_schedule_date", columnList = "exam_date")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamSchedule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId;
    
    @Column(name = "exam_id", nullable = false)
    private Long examId;
    
    @Column(name = "section_subject_id", nullable = false)
    private Long sectionSubjectId;
    
    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;
    
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;
    
    @Column(name = "total_marks", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalMarks;
    
    @Column(name = "passing_marks", nullable = false, precision = 10, scale = 2)
    private BigDecimal passingMarks;
    
    @Column(name = "room_number", length = 50)
    private String roomNumber;
    
    @Column(name = "invigilator_id")
    private Long invigilatorId;
    
    @Column(columnDefinition = "TEXT")
    private String instructions;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}