package com.sms.student.entity;

import com.sms.student.enums.ApplicationStatus;
import com.sms.student.enums.Gender;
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
@Table(name = "admission_applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"application_number"}),
       indexes = {
           @Index(name = "idx_application_school", columnList = "school_id"),
           @Index(name = "idx_application_number", columnList = "application_number"),
           @Index(name = "idx_application_status", columnList = "application_status")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId; // ✅ Reference only
    
    @Column(name = "application_number", unique = true, nullable = false, length = 50)
    private String applicationNumber;
    
    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;
    
    @Column(name = "academic_year_id")
    private Long academicYearId; // ✅ Reference to Academic service
    
    @Column(name = "grade_id")
    private Long gradeId; // ✅ Reference to Academic service
    
    // Student Details
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 20)
    private String phone;
    
    @Column(length = 100)
    private String nationality;
    
    @Column(length = 100)
    private String religion;
    
    @Column(length = 100)
    private String category;
    
    @Column(name = "blood_group", length = 10)
    private String bloodGroup;
    
    // Guardian Details
    @Column(name = "father_name", length = 200)
    private String fatherName;
    
    @Column(name = "father_phone", length = 20)
    private String fatherPhone;
    
    @Column(name = "father_email", length = 100)
    private String fatherEmail;
    
    @Column(name = "father_occupation", length = 200)
    private String fatherOccupation;
    
    @Column(name = "mother_name", length = 200)
    private String motherName;
    
    @Column(name = "mother_phone", length = 20)
    private String motherPhone;
    
    @Column(name = "mother_email", length = 100)
    private String motherEmail;
    
    @Column(name = "mother_occupation", length = 200)
    private String motherOccupation;
    
    // Address
    @Column(name = "current_address", columnDefinition = "TEXT")
    private String currentAddress;
    
    @Column(name = "permanent_address", columnDefinition = "TEXT")
    private String permanentAddress;
    
    @Column(length = 100)
    private String city;
    
    @Column(length = 100)
    private String state;
    
    @Column(name = "postal_code", length = 20)
    private String postalCode;
    
    // Previous Education
    @Column(name = "previous_school", length = 200)
    private String previousSchool;
    
    @Column(name = "previous_class", length = 50)
    private String previousClass;
    
    // Application Status
    @Enumerated(EnumType.STRING)
    @Column(name = "application_status", nullable = false, length = 20)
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
    
    @Column(name = "approved_by")
    private Long approvedBy; // ✅ Reference to User service
    
    @Column(name = "approved_date")
    private LocalDate approvedDate;
    
    @Column(name = "student_id")
    private Long studentId; // ✅ Reference after admission
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}