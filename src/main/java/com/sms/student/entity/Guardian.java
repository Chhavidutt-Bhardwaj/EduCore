package com.sms.student.entity;

import com.sms.student.enums.GuardianRelation;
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
@Table(name = "guardians",
       indexes = {
           @Index(name = "idx_guardian_school", columnList = "school_id"),
           @Index(name = "idx_guardian_student", columnList = "student_id"),
           @Index(name = "idx_guardian_user", columnList = "user_id"),
           @Index(name = "idx_guardian_primary", columnList = "is_primary")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Guardian {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId; // ✅ Reference only
    
    @Column(name = "student_id", nullable = false)
    private Long studentId; // ✅ Reference only
    
    @Column(name = "user_id")
    private Long userId; // ✅ Reference only (optional)
    
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GuardianRelation relation;
    
    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 200)
    private String occupation;
    
    @Column(length = 200)
    private String organization;
    
    @Column(length = 100)
    private String designation;
    
    @Column(name = "annual_income", precision = 15, scale = 2)
    private BigDecimal annualIncome;
    
    @Column(length = 100)
    private String qualification;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "office_address", columnDefinition = "TEXT")
    private String officeAddress;
    
    @Column(name = "office_phone", length = 20)
    private String officePhone;
    
    @Column(name = "is_primary")
    private Boolean isPrimary = false;
    
    @Column(name = "is_emergency_contact")
    private Boolean isEmergencyContact = false;
    
    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;
    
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