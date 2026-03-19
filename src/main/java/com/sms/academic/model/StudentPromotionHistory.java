package com.sms.academic.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_promotion_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentPromotionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "exam_id")
    private Long examId;

    @Column(name = "from_section_id")
    private Long fromSectionId;

    @Column(name = "to_section_id", nullable = false)
    private Long toSectionId;

    @Column(name = "from_academic_year_id")
    private Long fromAcademicYearId;

    @Column(name = "to_academic_year_id", nullable = false)
    private Long toAcademicYearId;

    @Column(name = "promotion_status", nullable = false, length = 20)
    private String promotionStatus; // PROMOTED / DETAINED

    @Column(name = "exam_percentage", precision = 5, scale = 2)
    private BigDecimal examPercentage;

    @Column(name = "attendance_percentage", precision = 5, scale = 2)
    private BigDecimal attendancePercentage;

    @Column(name = "promoted_by")
    private Long promotedBy;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @CreationTimestamp
    @Column(name = "promoted_at", updatable = false)
    private LocalDateTime promotedAt;
}