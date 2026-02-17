package com.sms.user.entity;

import com.sms.user.enums.SubscriptionPlan;
import com.sms.user.enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "schools",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "subdomain"),
           @UniqueConstraint(columnNames = "school_code"),
           @UniqueConstraint(columnNames = "email")
       },
       indexes = {
           @Index(name = "idx_school_subdomain", columnList = "subdomain"),
           @Index(name = "idx_school_code", columnList = "school_code")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class School {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String subdomain;
    
    @Column(name = "school_name", nullable = false)
    private String schoolName;
    
    @Column(name = "school_code", nullable = false, unique = true, length = 50)
    private String schoolCode;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(length = 20)
    private String phone;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(length = 100)
    private String city;
    
    @Column(length = 100)
    private String state;
    
    @Column(length = 100)
    private String country;
    
    @Column(name = "postal_code", length = 20)
    private String postalCode;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_plan", length = 50)
    private SubscriptionPlan subscriptionPlan;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_status", length = 50)
    private SubscriptionStatus subscriptionStatus;
    
    @Column(name = "trial_end_date")
    private LocalDateTime trialEndDate;
    
    @Column(name = "subscription_start_date")
    private LocalDateTime subscriptionStartDate;
    
    @Column(name = "subscription_end_date")
    private LocalDateTime subscriptionEndDate;
    
    @Column(name = "max_students")
    private Integer maxStudents;
    
    @Column(name = "logo_url", length = 500)
    private String logoUrl;
    
    @Column(length = 255)
    private String website;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}