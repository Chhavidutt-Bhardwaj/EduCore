package com.sms.student.entity;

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

@Entity
@Table(name = "student_health_records",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id"}),
       indexes = {
           @Index(name = "idx_health_school", columnList = "school_id"),
           @Index(name = "idx_health_student", columnList = "student_id")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentHealthRecord {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId; // ✅ Reference only
    
    @Column(name = "student_id", nullable = false)
    private Long studentId; // ✅ Reference only
    
    @Column(name = "checkup_date")
    private LocalDate checkupDate;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal height; // in cm
    
    @Column(precision = 5, scale = 2)
    private BigDecimal weight; // in kg
    
    @Column(precision = 5, scale = 2)
    private BigDecimal bmi;
    
    @Column(name = "vision_left", length = 50)
    private String visionLeft;
    
    @Column(name = "vision_right", length = 50)
    private String visionRight;
    
    @Column(name = "blood_pressure", length = 50)
    private String bloodPressure;
    
    @Column(name = "allergies", columnDefinition = "TEXT")
    private String allergies;
    
    @Column(name = "medical_conditions", columnDefinition = "TEXT")
    private String medicalConditions;
    
    @Column(name = "medications", columnDefinition = "TEXT")
    private String medications;
    
    @Column(name = "immunization_records", columnDefinition = "TEXT")
    private String immunizationRecords;
    
    @Column(name = "dental_checkup", columnDefinition = "TEXT")
    private String dentalCheckup;
    
    @Column(name = "general_health", columnDefinition = "TEXT")
    private String generalHealth;
    
    @Column(name = "emergency_instructions", columnDefinition = "TEXT")
    private String emergencyInstructions;
    
    @Column(name = "doctor_name", length = 200)
    private String doctorName;
    
    @Column(name = "doctor_phone", length = 20)
    private String doctorPhone;
    
    @Column(name = "doctor_remarks", columnDefinition = "TEXT")
    private String doctorRemarks;
    
    @Column(name = "last_checkup_date")
    private LocalDateTime lastCheckupDate;
    
    @Column(name = "next_checkup_date")
    private LocalDate nextCheckupDate;
    
    @Column(name = "created_by")
    private Long createdBy; // ✅ Reference only
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}