package com.sms.student.entity;

import com.sms.academic.entity.AcademicYear;
import com.sms.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_health_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentHealthRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "checkup_date", nullable = false)
    private LocalDate checkupDate;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal height; // cm
    
    @Column(precision = 5, scale = 2)
    private BigDecimal weight; // kg
    
    @Column(precision = 5, scale = 2)
    private BigDecimal bmi;
    
    @Column(name = "vision_left")
    private String visionLeft;
    
    @Column(name = "vision_right")
    private String visionRight;
    
    @Column(name = "blood_pressure")
    private String bloodPressure;
    
    @Column(name = "dental_checkup", columnDefinition = "TEXT")
    private String dentalCheckup;
    
    @Column(name = "general_health", columnDefinition = "TEXT")
    private String generalHealth;
    
    @Column(name = "doctor_name")
    private String doctorName;
    
    @Column(name = "doctor_remarks", columnDefinition = "TEXT")
    private String doctorRemarks;
    
    @Column(name = "next_checkup_date")
    private LocalDate nextCheckupDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

