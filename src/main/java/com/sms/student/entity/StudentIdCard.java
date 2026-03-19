package com.sms.student.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_id_cards",
       uniqueConstraints = @UniqueConstraint(columnNames = {"card_number"}),
       indexes = {
           @Index(name = "idx_idcard_student", columnList = "student_id"),
           @Index(name = "idx_idcard_year", columnList = "academic_year_id"),
           @Index(name = "idx_idcard_number", columnList = "card_number")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentIdCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId; // ✅ Reference only

    @Column(name = "academic_year_id", nullable = false)
    private Long academicYearId; // ✅ Reference to Academic service

    @Column(name = "card_number", unique = true, nullable = false, length = 50)
    private String cardNumber;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(length = 255)
    private String barcode;

    @Column(name = "qr_code", columnDefinition = "TEXT")
    private String qrCode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}