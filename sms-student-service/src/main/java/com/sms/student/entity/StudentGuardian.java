package com.sms.student.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_guardians",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "guardian_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentGuardian {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guardian_id", nullable = false)
    private Guardian guardian;
    
    @Column(nullable = false)
    private String relationship; // FATHER, MOTHER, GUARDIAN, etc.
    
    @Column(name = "is_primary")
    private Boolean isPrimary = false;
    
    @Column(name = "can_pickup")
    private Boolean canPickup = true;
    
    @Column(name = "can_authorize")
    private Boolean canAuthorize = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}