package com.sms.academic.repository;

import com.sms.academic.model.AssignmentSubmission;
import com.sms.academic.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {
    
    List<AssignmentSubmission> findByAssignmentIdOrderBySubmissionDateDesc(Long assignmentId);
    
    List<AssignmentSubmission> findByStudentIdOrderBySubmissionDateDesc(Long studentId);
    
    List<AssignmentSubmission> findByStudentIdAndStatus(Long studentId, SubmissionStatus status);
    
    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    
    @Query("SELECT COUNT(asub) FROM AssignmentSubmission asub WHERE asub.assignmentId = :assignmentId " +
           "AND asub.status = :status")
    long countByAssignmentIdAndStatus(@Param("assignmentId") Long assignmentId, 
                                       @Param("status") SubmissionStatus status);
}