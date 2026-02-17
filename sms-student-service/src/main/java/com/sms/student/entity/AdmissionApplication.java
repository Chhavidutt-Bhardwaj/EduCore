package com.sms.student.entity;

import com.sms.academic.entity.AcademicYear;
import com.sms.academic.entity.Grade;
import com.sms.student.enums.ApplicationStatus;
import com.sms.user.entity.School;
import com.sms.user.entity.User;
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
@Table(name = "admission_applications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;
    
    @Column(name = "application_number", unique = true, nullable = false)
    private String applicationNumber;
    
    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id")
    private AcademicYear academicYear;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grade_id")
    private Grade grade;
    
    // Student Details
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Column(nullable = false)
    private String gender;
    
    private String email;
    private String phone;
    private String nationality;
    private String religion;
    private String category;
    
    @Column(name = "blood_group")
    private String bloodGroup;
    
    // Guardian Details
    @Column(name = "father_name")
    private String fatherName;
    
    @Column(name = "father_phone")
    private String fatherPhone;
    
    @Column(name = "father_email")
    private String fatherEmail;
    
    @Column(name = "father_occupation")
    private String fatherOccupation;
    
    @Column(name = "mother_name")
    private String motherName;
    
    @Column(name = "mother_phone")
    private String motherPhone;
    
    @Column(name = "mother_email")
    private String motherEmail;
    
    @Column(name = "mother_occupation")
    private String motherOccupation;
    
    // Address
    @Column(name = "current_address", columnDefinition = "TEXT")
    private String currentAddress;
    
    @Column(name = "permanent_address", columnDefinition = "TEXT")
    private String permanentAddress;
    
    private String city;
    private String state;
    
    @Column(name = "postal_code")
    private String postalCode;
    
    // Previous Education
    @Column(name = "previous_school")
    private String previousSchool;
    
    @Column(name = "previous_class")
    private String previousClass;
    
    // Application Status
    @Enumerated(EnumType.STRING)
    @Column(name = "application_status")
    private ApplicationStatus applicationStatus = ApplicationStatus.SUBMITTED;
    
    @Column(name = "interview_scheduled")
    private Boolean interviewScheduled = false;
    
    @Column(name = "interview_date")
    private LocalDate interviewDate;
    
    @Column(name = "interview_time")
    private LocalTime interviewTime;
    
    @Column(name = "interview_remarks", columnDefinition = "TEXT")
    private String interviewRemarks;
    
    @Column(name = "admission_test_required")
    private Boolean admissionTestRequired = false;
    
    @Column(name = "admission_test_date")
    private LocalDate admissionTestDate;
    
    @Column(name = "admission_test_score", precision = 5, scale = 2)
    private BigDecimal admissionTestScore;
    
    @Column(name = "admission_test_remarks", columnDefinition = "TEXT")
    private String admissionTestRemarks;
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;
    
    @Column(name = "approved_date")
    private LocalDate approvedDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

