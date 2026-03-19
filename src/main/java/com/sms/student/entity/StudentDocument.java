package com.sms.student.entity;

import com.sms.student.enums.DocumentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_documents",
       indexes = {
           @Index(name = "idx_document_school", columnList = "school_id"),
           @Index(name = "idx_document_student", columnList = "student_id"),
           @Index(name = "idx_document_type", columnList = "document_type")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDocument {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "school_id", nullable = false)
    private Long schoolId; // ✅ Reference only
    
    @Column(name = "student_id", nullable = false)
    private Long studentId; // ✅ Reference only
    
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 50)
    private DocumentType documentType;
    
    @Column(name = "document_name", nullable = false)
    private String documentName;
    
    @Column(name = "document_url", nullable = false, length = 500)
    private String documentUrl;
    
    @Column(name = "document_number", length = 100)
    private String documentNumber;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "file_type", length = 50)
    private String fileType;
    
    @Column(name = "issue_date")
    private LocalDate issueDate;
    
    @Column(name = "expiry_date")
    private LocalDate expiryDate;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "uploaded_by")
    private Long uploadedBy; // ✅ Reference only
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}