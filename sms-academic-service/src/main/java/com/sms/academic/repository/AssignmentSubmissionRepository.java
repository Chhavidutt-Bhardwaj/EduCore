// File: sms-academic-service/src/main/java/com/sms/academic/repository/AssignmentSubmissionRepository.java
package com.sms.academic.repository;

import com.sms.academic.model.AssignmentSubmission;
import com.sms.academic.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {
    
    List<AssignmentSubmission> findByAssignmentIdOrderBySubmissionDateDesc(Long assignmentId);
    
    List<AssignmentSubmission> findByStudentIdOrderBySubmissionDateDesc(Long studentId);
    
    List<AssignmentSubmission> findByStudentId(Long studentId);
    
    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    
    long countByAssignmentId(Long assignmentId);
    
    long countByAssignmentIdAndStatus(Long assignmentId, SubmissionStatus status);
}