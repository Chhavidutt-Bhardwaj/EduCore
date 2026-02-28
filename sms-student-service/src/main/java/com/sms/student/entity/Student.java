package com.sms.student.entity;

import com.sms.student.enums.BloodGroup;
import com.sms.student.enums.Gender;
import com.sms.student.enums.StudentStatus;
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
@Table(name = "students",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"school_id", "admission_number"}),
                @UniqueConstraint(columnNames = {"school_id", "user_id"})
        },
        indexes = {
                @Index(name = "idx_student_school", columnList = "school_id"),
                @Index(name = "idx_student_admission", columnList = "admission_number"),
                @Index(name = "idx_student_user", columnList = "user_id"),
                @Index(name = "idx_student_status", columnList = "status")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId; // ✅ Reference only

    @Column(name = "user_id", nullable = false)
    private Long userId; // ✅ Reference only

    @Column(name = "admission_number", nullable = false, length = 50)
    private String admissionNumber;

    @Column(name = "roll_number", length = 50)
    private String rollNumber;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", length = 10)
    private BloodGroup bloodGroup;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(length = 100)
    private String nationality;

    @Column(length = 100)
    private String religion;

    @Column(length = 100)
    private String caste;

    @Column(length = 100)
    private String category;

    @Column(name = "aadhar_number", length = 20)
    private String aadharNumber;

    @Column(name = "place_of_birth")
    private String placeOfBirth;

    @Column(name = "previous_school")
    private String previousSchool;

    @Column(name = "previous_class")
    private String previousClass;

    @Column(name = "transfer_certificate_number")
    private String transferCertificateNumber;

    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;

    @Column(name = "medical_conditions", columnDefinition = "TEXT")
    private String medicalConditions;

    @Column(columnDefinition = "TEXT")
    private String allergies;

    @Column(name = "emergency_contact_name")
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "emergency_contact_relation")
    private String emergencyContactRelation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StudentStatus status = StudentStatus.ACTIVE;

    @Column(name = "is_transport_required")
    private Boolean isTransportRequired = false;

    @Column(name = "is_hostel_required")
    private Boolean isHostelRequired = false;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}