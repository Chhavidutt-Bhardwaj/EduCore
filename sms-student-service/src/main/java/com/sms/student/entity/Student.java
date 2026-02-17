package com.sms.student.entity;

import com.sms.student.enums.Category;
import com.sms.student.enums.StudentStatus;
import com.sms.user.entity.School;
import com.sms.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;
    
    @Column(name = "admission_number", unique = true, nullable = false)
    private String admissionNumber;
    
    @Column(name = "roll_number")
    private String rollNumber;
    
    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;
    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Column(name = "place_of_birth")
    private String placeOfBirth;
    
    private String nationality;
    private String religion;
    private String caste;
    
    @Enumerated(EnumType.STRING)
    private Category category;
    
    @Column(name = "blood_group")
    private String bloodGroup;
    
    @Column(name = "aadhar_number")
    private String aadharNumber;
    
    @Column(name = "previous_school")
    private String previousSchool;
    
    @Column(name = "previous_class")
    private String previousClass;
    
    @Column(name = "transfer_certificate_number")
    private String transferCertificateNumber;
    
    @Column(name = "medical_conditions", columnDefinition = "TEXT")
    private String medicalConditions;
    
    @Column(columnDefinition = "TEXT")
    private String allergies;
    
    @Column(name = "emergency_contact_name")
    private String emergencyContactName;
    
    @Column(name = "emergency_contact_phone")
    private String emergencyContactPhone;
    
    @Column(name = "emergency_contact_relation")
    private String emergencyContactRelation;
    
    @Column(name = "student_photo_url", length = 500)
    private String studentPhotoUrl;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "current_status")
    private StudentStatus currentStatus = StudentStatus.ACTIVE;
    
    @Column(name = "is_transport_required")
    private Boolean isTransportRequired = false;
    
    @Column(name = "is_hostel_required")
    private Boolean isHostelRequired = false;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentGuardian> guardians = new ArrayList<>();
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentAddress> addresses = new ArrayList<>();
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentEnrollment> enrollments = new ArrayList<>();
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentDocument> documents = new ArrayList<>();
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

