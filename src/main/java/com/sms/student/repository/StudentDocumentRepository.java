package com.sms.student.repository;

import com.sms.student.entity.StudentDocument;
import com.sms.student.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentDocumentRepository extends JpaRepository<StudentDocument, Long> {
    
    List<StudentDocument> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    
    List<StudentDocument> findByStudentIdAndDocumentType(Long studentId, DocumentType documentType);
    
    long countByStudentId(Long studentId);
}