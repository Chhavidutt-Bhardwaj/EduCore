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
@Table(name = "student_achievements",
       indexes = {
           @Index(name = "idx_achievement_student", columnList = "student_id"),
           @Index(name = "idx_achievement_date", columnList = "achievement_date")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId; // ✅ Reference only

    @Column(name = "achievement_type", nullable = false, length = 100)
    private String achievementType; // ACADEMIC, SPORTS, CULTURAL, etc.

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "achievement_date", nullable = false)
    private LocalDate achievementDate;

    @Column(length = 50)
    private String level; // SCHOOL, DISTRICT, STATE, NATIONAL, INTERNATIONAL

    @Column(length = 50)
    private String position; // 1st, 2nd, 3rd, Participant

    @Column(name = "certificate_url", length = 500)
    private String certificateUrl;

    @Column(name = "created_by")
    private Long createdBy; // ✅ Reference only

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}