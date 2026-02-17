package com.sms.student.entity;

import com.sms.student.enums.GuardianType;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "guardians")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Guardian {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "guardian_type", nullable = false)
    private GuardianType guardianType;
    
    private String occupation;
    private String organization;
    private String designation;
    
    @Column(name = "annual_income", precision = 15, scale = 2)
    private BigDecimal annualIncome;
    
    private String qualification;
    
    @Column(name = "office_address", columnDefinition = "TEXT")
    private String officeAddress;
    
    @Column(name = "office_phone")
    private String officePhone;
    
    @Column(name = "photo_url", length = 500)
    private String photoUrl;
    
    @Column(name = "is_primary_contact")
    private Boolean isPrimaryContact = false;
    
    @OneToMany(mappedBy = "guardian", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentGuardian> students = new ArrayList<>();
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

